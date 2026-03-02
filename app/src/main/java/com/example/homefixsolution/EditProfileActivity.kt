package com.example.homefixsolution

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme
import java.util.Calendar

class EditProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                MainScaffold(currentScreen = "Account", showBottomBar = false, showHeader = false) { paddingValues ->
                    EditProfileScreen(paddingValues)
                }
            }
        }
    }
}

@Composable
fun EditProfileScreen(paddingValues: PaddingValues) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // State for fields
    var firstName by remember { mutableStateOf("Reymart") }
    var middleName by remember { mutableStateOf("Najera") }
    var lastName by remember { mutableStateOf("Subang") }
    var birthdate by remember { mutableStateOf("07/21/1997") }
    var email by remember { mutableStateOf("reymartnajera21@gmail.com") }
    var mobileNumber by remember { mutableStateOf("09123456789") }

    val calendar = Calendar.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Header with Back Button and Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { (context as? ComponentActivity)?.finish() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF1A3A52))
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Edit Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A3A52)
            )
            Spacer(modifier = Modifier.weight(1.2f))
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Profile Picture with Camera Icon Overlay
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = Color.Gray
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A3A52))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change Photo",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Form Fields
        EditProfileField(label = "First Name", value = firstName, placeholder = "First Name") { firstName = it }
        Spacer(modifier = Modifier.height(16.dp))
        
        EditProfileField(label = "Middle Name", value = middleName, placeholder = "Middle Name") { middleName = it }
        Spacer(modifier = Modifier.height(16.dp))
        
        EditProfileField(label = "Last Name", value = lastName, placeholder = "Last Name") { lastName = it }
        Spacer(modifier = Modifier.height(16.dp))

        // Birthdate with DatePicker
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Birthdate", fontSize = 14.sp, color = Color(0xFF1A3A52), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = birthdate,
                    onValueChange = { },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledBorderColor = Color.LightGray,
                        disabledTextColor = Color.Black,
                        disabledContainerColor = Color(0xFFF9F9F9)
                    )
                )
                Box(modifier = Modifier.matchParentSize().clickable {
                    DatePickerDialog(context, { _, y, m, d ->
                        birthdate = "${(m + 1).toString().padStart(2, '0')}/${d.toString().padStart(2, '0')}/$y"
                    }, 1997, 6, 21).show()
                })
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        EditProfileField(label = "Email", value = email, placeholder = "Email") { email = it }
        Spacer(modifier = Modifier.height(16.dp))
        
        // Mobile Number section with 11-digit restriction
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Mobile Number", fontSize = 14.sp, color = Color(0xFF1A3A52), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = mobileNumber,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 11) {
                        mobileNumber = input
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF1A3A52),
                    unfocusedBorderColor = Color.LightGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color(0xFFF9F9F9)
                ),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Save Button
        Button(
            onClick = {
                if (mobileNumber.length < 11) {
                    Toast.makeText(context, "Mobile number must be 11 digits", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
                    (context as? ComponentActivity)?.finish()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A3A52)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Save", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun EditProfileField(label: String, value: String, placeholder: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 14.sp, color = Color(0xFF1A3A52), fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 14.sp, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF1A3A52),
                unfocusedBorderColor = Color.LightGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color(0xFFF9F9F9)
            ),
            singleLine = true
        )
    }
}
