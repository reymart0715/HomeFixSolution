package com.example.homefixsolution

import android.util.Patterns
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    val email = mutableStateOf("")
    val password = mutableStateOf("")
    val passwordVisible = mutableStateOf(false)
    
    val errorMessage = mutableStateOf<String?>(null)
    val loginSuccess = mutableStateOf(false)
    val isLoading = mutableStateOf(false)

    fun login() {
        val emailText = email.value.trim()
        val passwordText = password.value
        
        errorMessage.value = null
        
        if (emailText.isEmpty()) {
            errorMessage.value = "Email is required."
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
            errorMessage.value = "Please enter a valid email address."
            return
        }
        if (passwordText.isEmpty()) {
            errorMessage.value = "Password is required."
            return
        }

        isLoading.value = true
        viewModelScope.launch {
            // 1. Attempt Sign In
            val result = UserRepository.signInWithEmail(emailText, passwordText)
            
            if (result.isSuccess) {
                loginSuccess.value = true
            } else {
                val exception = result.exceptionOrNull()
                
                // 2. Handle specific Sign In errors
                if (exception is FirebaseAuthInvalidUserException) {
                    // User does not exist -> Try Auto-Registration
                    attemptRegistration(emailText, passwordText)
                } else if (exception is FirebaseAuthInvalidCredentialsException) {
                    // Password is wrong or account disabled -> Don't register, just show error
                    errorMessage.value = "Incorrect password or invalid credentials."
                } else {
                    // Network error or other issues
                    errorMessage.value = "Login failed: ${exception?.message}"
                }
            }
            isLoading.value = false
        }
    }
    
    private suspend fun attemptRegistration(email: String, pass: String) {
        val newProfile = UserProfile(
            email = email,
            firstName = "Test",
            lastName = "User",
            mobileE164 = "+639000000000"
        )
        val regResult = UserRepository.createUserWithEmail(email, pass, newProfile)
        
        if (regResult.isSuccess) {
            loginSuccess.value = true
        } else {
            val regEx = regResult.exceptionOrNull()
            if (regEx is FirebaseFirestoreException && regEx.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                errorMessage.value = "Account created but profile failed. Please Deploy Firestore Rules via Console."
                // Technically account auth exists now, so we could allow login, but profile is missing.
                // Let's allow it so they can at least get in.
                loginSuccess.value = true 
            } else if (regEx is FirebaseAuthUserCollisionException) {
                errorMessage.value = "Email already in use (Logic Error)." 
            } else {
                errorMessage.value = "Auto-Registration failed: ${regEx?.message}"
            }
        }
    }
    
    fun resetError() {
        errorMessage.value = null
    }
}
