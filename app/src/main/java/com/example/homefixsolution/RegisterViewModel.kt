package com.example.homefixsolution

import android.util.Patterns
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    // State Fields
    val step = mutableIntStateOf(1)
    val firstName = mutableStateOf("")
    val middleName = mutableStateOf("")
    val lastName = mutableStateOf("")
    val birthdate = mutableStateOf("")
    val mobileNumber = mutableStateOf("")
    val email = mutableStateOf("")
    val password = mutableStateOf("")
    val verifyPassword = mutableStateOf("")
    
    val passwordVisible = mutableStateOf(false)
    val verifyPasswordVisible = mutableStateOf(false)

    // Error States
    val errorMessage = mutableStateOf<String?>(null)
    val registrationSuccess = mutableStateOf(false)

    // Regular expressions
    // Ensures at least 2 characters: 1st char is letter, followed by 1 to 49 letters/spaces/hyphens
    private val nameRegex = Regex("^[A-Za-z][A-Za-z\\s-]{1,49}$")
    private val strongPasswordRegex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).+$")

    fun onNextStep1(): Boolean {
        errorMessage.value = null
        if (!firstName.value.matches(nameRegex)) {
            errorMessage.value = "Invalid First Name (must be at least 2 characters)"
            return false
        }
        if (middleName.value.isNotEmpty() && !middleName.value.matches(nameRegex)) {
            errorMessage.value = "Invalid Middle Name (must be at least 2 characters)"
            return false
        }
        if (!lastName.value.matches(nameRegex)) {
            errorMessage.value = "Invalid Last Name (must be at least 2 characters)"
            return false
        }
        if (birthdate.value.isBlank()) {
            errorMessage.value = "Please select birthdate"
            return false
        }
        if (mobileNumber.value.length != 11) {
            errorMessage.value = "Please enter valid mobile number"
            return false
        }
        step.intValue = 2
        return true
    }

    fun onNextStep2(): Boolean {
        errorMessage.value = null
        if (!Patterns.EMAIL_ADDRESS.matcher(email.value.trim()).matches()) {
            errorMessage.value = "Invalid email format"
            return false
        }
        return true
    }
    
    fun register() {
        errorMessage.value = null
        if (password.value.length < 8) { 
            errorMessage.value = "Password is too short"
            return 
        }
        if (!strongPasswordRegex.matches(password.value)) { 
            errorMessage.value = "Password must have Special char, Number, Upper, and Lowercase"
            return 
        }
        if (password.value != verifyPassword.value) { 
            errorMessage.value = "Passwords do not match"
            return 
        }

        viewModelScope.launch {
            val normalizedMobile = if (mobileNumber.value.startsWith("09")) "+63" + mobileNumber.value.substring(1) else mobileNumber.value
            val profile = UserProfile(
                firstName = firstName.value, 
                middleName = if (middleName.value.isBlank()) null else middleName.value, 
                lastName = lastName.value, 
                birthdate = birthdate.value, 
                mobileE164 = normalizedMobile
            )
            val result = UserRepository.createUserWithEmail(email = email.value.trim(), password = password.value, profile = profile)
            if (result.isSuccess) {
                registrationSuccess.value = true
            } else {
                errorMessage.value = "Registration failed: ${result.exceptionOrNull()?.message}"
            }
        }
    }
    
    fun resetError() {
        errorMessage.value = null
    }
}
