package com.example.homefixsolution

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme
import java.util.Calendar

class RegisterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFE9E9E9)) {
                    RegisterScreen()
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(viewModel: RegisterViewModel = viewModel()) {
    val context = LocalContext.current
    val mainScrollState = rememberScrollState()

    // Observe ViewModel State
    val step = viewModel.step.intValue
    val firstName = viewModel.firstName.value
    val middleName = viewModel.middleName.value
    val lastName = viewModel.lastName.value
    val birthdate = viewModel.birthdate.value
    val mobileNumber = viewModel.mobileNumber.value
    val email = viewModel.email.value
    val password = viewModel.password.value
    val verifyPassword = viewModel.verifyPassword.value
    
    val passwordVisible = viewModel.passwordVisible.value
    val verifyPasswordVisible = viewModel.verifyPasswordVisible.value

    val errorMessage = viewModel.errorMessage.value
    val registrationSuccess = viewModel.registrationSuccess.value

    val calendar = Calendar.getInstance()

    // Side Effects
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.resetError() 
        }
    }

    LaunchedEffect(registrationSuccess) {
        if (registrationSuccess) {
            Toast.makeText(context, "Registered successfully", Toast.LENGTH_SHORT).show()
            context.startActivity(Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK })
            (context as? ComponentActivity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE9E9E9)),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(mainScrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.main_logo),
                contentDescription = "Logo",
                modifier = Modifier.fillMaxWidth(1.0f),
                contentScale = ContentScale.FillWidth
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-50).dp),
                shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    when (step) {
                        1 -> {
                            // Part 1: Basic Info
                            RegisterLabelText("First Name")
                            RegisterInputField(firstName, { viewModel.firstName.value = it }, capitalization = KeyboardCapitalization.Words)
                            Spacer(modifier = Modifier.height(10.dp))

                            RegisterLabelText("Middle Name (Optional)")
                            RegisterInputField(middleName, { viewModel.middleName.value = it }, capitalization = KeyboardCapitalization.Words)
                            Spacer(modifier = Modifier.height(10.dp))

                            RegisterLabelText("Last Name")
                            RegisterInputField(lastName, { viewModel.lastName.value = it }, capitalization = KeyboardCapitalization.Words)
                            Spacer(modifier = Modifier.height(10.dp))

                            RegisterLabelText("Birthdate")
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = birthdate, onValueChange = { }, modifier = Modifier.fillMaxWidth().height(52.dp),
                                    readOnly = true, enabled = false, shape = RoundedCornerShape(10.dp),
                                    trailingIcon = { Image(painterResource(id = R.drawable.date_logo), null, modifier = Modifier.size(20.dp)) },
                                    colors = OutlinedTextFieldDefaults.colors(disabledBorderColor = Color(0xFFCCCCCC), disabledTextColor = Color.Black, disabledContainerColor = Color(0xFFF9F9F9)),
                                    singleLine = true, textStyle = TextStyle(fontSize = 14.sp)
                                )
                                Box(modifier = Modifier.matchParentSize().clickable {
                                    val datePickerDialog = DatePickerDialog(context, { _, y, m, d ->
                                        val selectedDate = Calendar.getInstance().apply { set(y, m, d) }
                                        val today = Calendar.getInstance()
                                        var age = today.get(Calendar.YEAR) - selectedDate.get(Calendar.YEAR)
                                        if (today.get(Calendar.DAY_OF_YEAR) < selectedDate.get(Calendar.DAY_OF_YEAR)) age--
                                        
                                        if (age < 16) Toast.makeText(context, "You must be atleast 16 years old", Toast.LENGTH_SHORT).show()
                                        else viewModel.birthdate.value = "${(m + 1).toString().padStart(2, '0')}/${d.toString().padStart(2, '0')}/$y"
                                    }, 2010, calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                                    val maxCalendar = Calendar.getInstance().apply { set(2010, 11, 31) }
                                    datePickerDialog.datePicker.maxDate = maxCalendar.timeInMillis
                                    datePickerDialog.show()
                                })
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            RegisterLabelText("Mobile")
                            OutlinedTextField(
                                value = mobileNumber,
                                onValueChange = { if (it.all { char -> char.isDigit() } && it.length <= 11) viewModel.mobileNumber.value = it },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(10.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFCCCCCC), unfocusedBorderColor = Color(0xFFDDDDDD), focusedContainerColor = Color(0xFFF9F9F9), unfocusedContainerColor = Color(0xFFF9F9F9)),
                                singleLine = true, textStyle = TextStyle(fontSize = 14.sp)
                            )

                            Spacer(modifier = Modifier.height(28.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Button(onClick = { (context as? ComponentActivity)?.finish() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Black), shape = RoundedCornerShape(10.dp), modifier = Modifier.width(115.dp).height(46.dp)) {
                                    Text("BACK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Button(onClick = {
                                    viewModel.onNextStep1()
                                }, colors = ButtonDefaults.buttonColors(containerColor = Color.Black), shape = RoundedCornerShape(10.dp), modifier = Modifier.width(115.dp).height(46.dp)) {
                                    Text("NEXT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                        2 -> {
                            // Part 2: Email Verification
                            RegisterLabelText("Email")
                            RegisterInputField(email, { viewModel.email.value = it })
                            Spacer(modifier = Modifier.height(28.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Button(onClick = { viewModel.step.intValue = 1 }, colors = ButtonDefaults.buttonColors(containerColor = Color.Black), shape = RoundedCornerShape(10.dp), modifier = Modifier.width(115.dp).height(56.dp)) {
                                    Text("BACK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Button(onClick = {
                                    if (viewModel.onNextStep2()) {
                                        val intent = Intent(context, EmailVerificationActivity::class.java)
                                        intent.putExtra("email", email.trim())
                                        context.startActivity(intent)
                                        viewModel.step.intValue = 3
                                    }
                                }, colors = ButtonDefaults.buttonColors(containerColor = Color.Black), shape = RoundedCornerShape(10.dp), modifier = Modifier.width(115.dp).height(56.dp)) {
                                    Text("SEND\nLINK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                        3 -> {
                            // Part 3: Passwords
                            RegisterLabelText("Password (8-12 chars)")
                            OutlinedTextField(
                                value = password, onValueChange = { if (it.length <= 12) viewModel.password.value = it },
                                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(10.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = { IconButton(onClick = { viewModel.passwordVisible.value = !passwordVisible }) { Icon(painterResource(id = android.R.drawable.ic_menu_view), null, modifier = Modifier.size(20.dp)) } },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFCCCCCC), unfocusedBorderColor = Color(0xFFDDDDDD), focusedContainerColor = Color(0xFFF9F9F9), unfocusedContainerColor = Color(0xFFF9F9F9)),
                                singleLine = true, textStyle = TextStyle(fontSize = 14.sp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            RegisterLabelText("Verify password")
                            OutlinedTextField(
                                value = verifyPassword, onValueChange = { if (it.length <= 12) viewModel.verifyPassword.value = it },
                                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(10.dp),
                                visualTransformation = if (verifyPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = { IconButton(onClick = { viewModel.verifyPasswordVisible.value = !verifyPasswordVisible }) { Icon(painterResource(id = android.R.drawable.ic_menu_view), null, modifier = Modifier.size(20.dp)) } },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFCCCCCC), unfocusedBorderColor = Color(0xFFDDDDDD), focusedContainerColor = Color(0xFFF9F9F9), unfocusedContainerColor = Color(0xFFF9F9F9)),
                                singleLine = true, textStyle = TextStyle(fontSize = 14.sp)
                            )

                            Spacer(modifier = Modifier.height(28.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Button(onClick = { viewModel.step.intValue = 2 }, colors = ButtonDefaults.buttonColors(containerColor = Color.Black), shape = RoundedCornerShape(10.dp), modifier = Modifier.width(115.dp).height(46.dp)) {
                                    Text("BACK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Button(onClick = {
                                    viewModel.register()
                                }, colors = ButtonDefaults.buttonColors(containerColor = Color.Black), shape = RoundedCornerShape(10.dp), modifier = Modifier.width(115.dp).height(46.dp)) {
                                    Text("CREATE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun RegisterLabelText(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF444444),
        modifier = Modifier.padding(bottom = 2.dp, start = 0.dp)
    )
}

@Composable
fun RegisterInputField(
    value: String, 
    onValueChange: (String) -> Unit, 
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(10.dp),
        keyboardOptions = KeyboardOptions(capitalization = capitalization),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFCCCCCC),
            unfocusedBorderColor = Color(0xFFDDDDDD),
            focusedContainerColor = Color(0xFFF9F9F9),
            unfocusedContainerColor = Color(0xFFF9F9F9)
        ),
        singleLine = true,
        textStyle = TextStyle(fontSize = 14.sp, textAlign = TextAlign.Start)
    )
}
