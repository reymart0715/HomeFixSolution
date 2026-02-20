package com.example.homefixsolution

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme
import java.util.Calendar

class RegisterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    RegisterScreen()
                }
            }
        }
    }
}

@Composable
fun RegisterScreen() {
    val context = LocalContext.current

    // Step state: 1 = name+birth+number step, 2 = account step
    val step = remember { mutableStateOf(1) }

    // Step 1 fields
    val firstName = remember { mutableStateOf("") }
    val middleName = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val birthdate = remember { mutableStateOf("") }
    val number = remember { mutableStateOf("") }

    // Step 2 fields
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val verifyPassword = remember { mutableStateOf("") }

    // Date picker helper
    val calendar = Calendar.getInstance()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // Logo
            Image(
                painter = painterResource(id = R.drawable.homefixsolution_logo),
                contentDescription = "HomeFixSolution Logo",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Card container resembling the design
            Card(
                modifier = Modifier
                    .width(320.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (step.value == 1) {
                        // Step 1: First/Middle/Last/Birthdate/Number
                        OutlinedTextField(
                            value = firstName.value,
                            onValueChange = { firstName.value = it },
                            label = { Text(text = "First Name") },
                            singleLine = true,
                            maxLines = 1,
                            minLines = 1,
                            textStyle = TextStyle(fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier
                                .width(280.dp)
                                .height(56.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = middleName.value,
                            onValueChange = { middleName.value = it },
                            label = { Text(text = "Middle Name") },
                            singleLine = true,
                            maxLines = 1,
                            minLines = 1,
                            textStyle = TextStyle(fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier
                                .width(280.dp)
                                .height(56.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = lastName.value,
                            onValueChange = { lastName.value = it },
                            label = { Text(text = "Last Name") },
                            singleLine = true,
                            maxLines = 1,
                            minLines = 1,
                            textStyle = TextStyle(fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier
                                .width(280.dp)
                                .height(56.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Birthdate field: read-only text field that shows DatePicker on click
                        OutlinedTextField(
                            value = birthdate.value,
                            onValueChange = { /* read-only */ },
                            label = { Text(text = "Birthdate") },
                            readOnly = true,
                            singleLine = true,
                            maxLines = 1,
                            minLines = 1,
                            textStyle = TextStyle(fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier
                                .width(280.dp)
                                .height(56.dp)
                                .clickable {
                                    val year = calendar.get(Calendar.YEAR)
                                    val month = calendar.get(Calendar.MONTH)
                                    val day = calendar.get(Calendar.DAY_OF_MONTH)
                                    DatePickerDialog(context, { _, y, m, d ->
                                        // format mm/dd/yyyy
                                        val mm = (m + 1).toString().padStart(2, '0')
                                        val dd = d.toString().padStart(2, '0')
                                        birthdate.value = "${mm}/${dd}/${y}"
                                    }, year, month, day).show()
                                }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = number.value,
                            onValueChange = { number.value = it },
                            label = { Text(text = "Number") },
                            singleLine = true,
                            maxLines = 1,
                            minLines = 1,
                            textStyle = TextStyle(fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier
                                .width(280.dp)
                                .height(56.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Button(
                                onClick = {
                                    // BACK -> finish activity
                                    (context as? ComponentActivity)?.finish()
                                },
                                modifier = Modifier.width(120.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "BACK", color = Color.White)
                            }

                            Button(
                                onClick = {
                                    // Validation: require first, last, birthdate, and number
                                    if (firstName.value.trim().isEmpty() || lastName.value.trim().isEmpty() || birthdate.value.trim().isEmpty() || number.value.trim().isEmpty()) {
                                        Toast.makeText(context, "Please complete all personal details", Toast.LENGTH_SHORT).show()
                                    } else {
                                        step.value = 2
                                    }
                                },
                                modifier = Modifier.width(120.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "NEXT", color = Color.White)
                            }
                        }

                    } else {
                        // Step 2: Email / Password / Verify Password
                        OutlinedTextField(
                            value = email.value,
                            onValueChange = { email.value = it },
                            label = { Text(text = "Create Email") },
                            singleLine = true,
                            maxLines = 1,
                            minLines = 1,
                            textStyle = TextStyle(fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier
                                .width(280.dp)
                                .height(56.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = password.value,
                            onValueChange = { password.value = it },
                            label = { Text(text = "Create Password") },
                            singleLine = true,
                            maxLines = 1,
                            minLines = 1,
                            textStyle = TextStyle(fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(),
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier
                                .width(280.dp)
                                .height(56.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = verifyPassword.value,
                            onValueChange = { verifyPassword.value = it },
                            label = { Text(text = "Verify Password") },
                            singleLine = true,
                            maxLines = 1,
                            minLines = 1,
                            textStyle = TextStyle(fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(),
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier
                                .width(280.dp)
                                .height(56.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Button(
                                onClick = {
                                    // Validate fields
                                    val emailText = email.value.trim()
                                    val pass = password.value
                                    val passVerify = verifyPassword.value

                                    if (emailText.isEmpty() || pass.isEmpty() || passVerify.isEmpty()) {
                                        Toast.makeText(context, "Please complete all fields", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }

                                    if (!Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
                                        Toast.makeText(context, "Enter a valid email", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }

                                    if (pass != passVerify) {
                                        Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }

                                    // Registration successful (placeholder)
                                    Toast.makeText(context, "Registered successfully", Toast.LENGTH_SHORT).show()
                                    (context as? ComponentActivity)?.finish()

                                },
                                modifier = Modifier.width(160.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "REGISTER", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
