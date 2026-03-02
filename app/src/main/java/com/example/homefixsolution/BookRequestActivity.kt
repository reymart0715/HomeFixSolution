package com.example.homefixsolution

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme
import kotlinx.coroutines.launch
import java.util.Calendar

class BookRequestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                MainScaffold(currentScreen = "Book", showBottomBar = false) { paddingValues ->
                    BookRequestScreen(paddingValues)
                }
            }
        }
    }
}

@Composable
fun BookRequestScreen(paddingValues: PaddingValues) {
    val context = LocalContext.current
    
    val deviceOptions = listOf("Aircon", "Washing Machine", "Refrigerator", "Television", "Electric Fan")
    val selectedDevice = remember { mutableStateOf("Device Name/Type") }
    val dropdownExpanded = remember { mutableStateOf(false) }

    val description = remember { mutableStateOf("") }
    
    val timeOptions = listOf("9am-10am", "10am-11am", "11am-12pm", "1pm-2pm", "2pm-3pm", "4pm-5pm")
    val selectedTime = remember { mutableStateOf("Preferred Time") }
    val timeDropdownExpanded = remember { mutableStateOf(false) }
    
    val preferredDate = remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> }
    val calendar = Calendar.getInstance()

    val modeTitle = RequestManager.currentDraftRequest?.additionalDetails?.uppercase() ?: "BOOK A REQUEST"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = modeTitle,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black,
            modifier = Modifier.padding(top = 32.dp, bottom = 24.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedDevice.value,
                        onValueChange = { },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        readOnly = true,
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledBorderColor = Color.LightGray,
                            disabledTextColor = if (selectedDevice.value == "Device Name/Type") Color.Gray else Color.Black,
                            disabledTrailingIconColor = Color.Black
                        )
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { dropdownExpanded.value = true })
                    
                    DropdownMenu(
                        expanded = dropdownExpanded.value,
                        onDismissRequest = { dropdownExpanded.value = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        deviceOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedDevice.value = option
                                    dropdownExpanded.value = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = description.value,
                    onValueChange = { description.value = it },
                    placeholder = { Text("Describe the issue..") },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Gray,
                        unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { launcher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("+ ", fontSize = 20.sp, color = Color.Black)
                        Text("Add Photo/Video", color = Color.Black, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedTime.value,
                        onValueChange = { },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        readOnly = true,
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            Image(painter = painterResource(id = R.drawable.time_logo), contentDescription = null, modifier = Modifier.size(24.dp))
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledBorderColor = Color.LightGray, 
                            disabledTextColor = if (selectedTime.value == "Preferred Time") Color.Gray else Color.Black
                        )
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { timeDropdownExpanded.value = true })
                    
                    DropdownMenu(
                        expanded = timeDropdownExpanded.value,
                        onDismissRequest = { timeDropdownExpanded.value = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        timeOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedTime.value = option
                                    timeDropdownExpanded.value = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = preferredDate.value,
                        onValueChange = { },
                        placeholder = { Text("Preffered Date") },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        readOnly = true,
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            Image(painter = painterResource(id = R.drawable.date_logo), contentDescription = null, modifier = Modifier.size(24.dp))
                        },
                        colors = OutlinedTextFieldDefaults.colors(disabledBorderColor = Color.LightGray, disabledTextColor = Color.Black)
                    )
                    Box(modifier = Modifier.matchParentSize().clickable {
                        val year = calendar.get(Calendar.YEAR)
                        val month = calendar.get(Calendar.MONTH)
                        val day = calendar.get(Calendar.DAY_OF_MONTH)
                        DatePickerDialog(context, { _, y, m, d ->
                            preferredDate.value = "${(m + 1).toString().padStart(2, '0')}/${d.toString().padStart(2, '0')}/${y}"
                        }, year, month, day).apply {
                            datePicker.minDate = System.currentTimeMillis() - 1000
                        }.show()
                    })
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = { 
                            val intent = Intent(context, ServiceModeActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                            context.startActivity(intent)
                            (context as? ComponentActivity)?.finish()
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("BACK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Button(
                        onClick = {
                            if (selectedDevice.value == "Device Name/Type" || description.value.isBlank() || selectedTime.value == "Preferred Time" || preferredDate.value.isBlank()) {
                                Toast.makeText(context, "Please fill in all details", Toast.LENGTH_SHORT).show()
                            } else {
                                val draft = RequestManager.currentDraftRequest
                                if (draft != null) {
                                    draft.deviceName = selectedDevice.value
                                    draft.issue = description.value
                                    draft.time = selectedTime.value
                                    draft.date = preferredDate.value
                                    
                                    if (draft.additionalDetails == "Home Service") {
                                        context.startActivity(Intent(context, SelectAddressActivity::class.java))
                                    } else {
                                        context.startActivity(Intent(context, ConfirmRequestActivity::class.java))
                                    }
                                    (context as? ComponentActivity)?.finish()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        val buttonText = if (RequestManager.currentDraftRequest?.additionalDetails == "Home Service") "NEXT" else "SUBMIT"
                        Text(buttonText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}
