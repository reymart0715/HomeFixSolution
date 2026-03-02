package com.example.homefixsolution

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme
import java.util.Calendar

class MyRequestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                MainScaffold(currentScreen = "History", showBottomBar = false) { paddingValues ->
                    MyRequestScreen(paddingValues)
                }
            }
        }
    }
}

@Composable
fun MyRequestScreen(paddingValues: PaddingValues) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("Pending") }
    
    var editingRequest by remember { mutableStateOf<ServiceRequest?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SERVICE HISTORY",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black,
            modifier = Modifier.padding(top = 32.dp, bottom = 24.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabButtonCompact(text = "Pending", isSelected = selectedTab == "Pending", modifier = Modifier.weight(1f)) { selectedTab = "Pending" }
            TabButtonCompact(text = "Confirmed", isSelected = selectedTab == "Confirmed", modifier = Modifier.weight(1f)) { selectedTab = "Confirmed" }
            TabButtonCompact(text = "History", isSelected = selectedTab == "History", modifier = Modifier.weight(1f)) { selectedTab = "History" }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (selectedTab == "Pending") {
            if (RequestManager.pendingRequests.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(text = "No pending requests found", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(RequestManager.pendingRequests) { request ->
                        RequestCard(
                            deviceName = request.deviceName,
                            issue = request.issue,
                            date = request.date,
                            onEdit = { editingRequest = request },
                            onCancel = { 
                                RequestManager.pendingRequests.remove(request)
                                Toast.makeText(context, "Request cancelled", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        } else {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(text = "No $selectedTab requests found", color = Color.Gray)
            }
        }

        Button(
            onClick = { 
                val intent = Intent(context, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                context.startActivity(intent)
                (context as? ComponentActivity)?.finish()
            },
            modifier = Modifier.fillMaxWidth(0.8f).height(56.dp).padding(bottom = 12.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text(text = "BACK", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Expanded Edit Dialog
        editingRequest?.let { request ->
            var tempDevice by remember { mutableStateOf(request.deviceName) }
            var tempIssue by remember { mutableStateOf(request.issue) }
            var tempTime by remember { mutableStateOf(request.time) }
            var tempDate by remember { mutableStateOf(request.date) }
            var tempHouseNo by remember { mutableStateOf(request.houseNo) }
            var tempStreet by remember { mutableStateOf(request.streetName) }
            var tempBarangay by remember { mutableStateOf(request.barangay) }
            
            var barangayExpanded by remember { mutableStateOf(false) }
            val barangayOptions = listOf("Malate", "Ermita", "Paco", "Intramuros", "Santa Ana")
            val calendar = Calendar.getInstance()

            AlertDialog(
                onDismissRequest = { editingRequest = null },
                title = { Text("Edit Request", fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        OutlinedTextField(value = tempDevice, onValueChange = { tempDevice = it }, label = { Text("Device Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = tempIssue, onValueChange = { tempIssue = it }, label = { Text("Issue Description") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Edit Time
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = tempTime, onValueChange = {}, label = { Text("Time") }, readOnly = true, modifier = Modifier.fillMaxWidth(),
                                trailingIcon = { Icon(painterResource(id = R.drawable.time_logo), null, modifier = Modifier.size(20.dp)) }
                            )
                            Box(modifier = Modifier.matchParentSize().clickable {
                                TimePickerDialog(context, { _, h, m -> tempTime = "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}" }, 12, 0, true).show()
                            })
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Edit Date
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = tempDate, onValueChange = {}, label = { Text("Date") }, readOnly = true, modifier = Modifier.fillMaxWidth(),
                                trailingIcon = { Icon(painterResource(id = R.drawable.date_logo), null, modifier = Modifier.size(20.dp)) }
                            )
                            Box(modifier = Modifier.matchParentSize().clickable {
                                DatePickerDialog(context, { _, y, m, d -> tempDate = "${(m+1).toString().padStart(2, '0')}/${d.toString().padStart(2, '0')}/$y" }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                            })
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(value = tempHouseNo, onValueChange = { tempHouseNo = it }, label = { Text("House No.") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = tempStreet, onValueChange = { tempStreet = it }, label = { Text("Street") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Edit Barangay Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = tempBarangay, onValueChange = {}, label = { Text("Barangay") }, readOnly = true, modifier = Modifier.fillMaxWidth(),
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                            )
                            Box(modifier = Modifier.matchParentSize().clickable { barangayExpanded = true })
                            DropdownMenu(expanded = barangayExpanded, onDismissRequest = { barangayExpanded = false }) {
                                barangayOptions.forEach { option ->
                                    DropdownMenuItem(text = { Text(option) }, onClick = { tempBarangay = option; barangayExpanded = false })
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val index = RequestManager.pendingRequests.indexOf(request)
                        if (index != -1) {
                            RequestManager.pendingRequests[index] = request.copy(
                                deviceName = tempDevice,
                                issue = tempIssue,
                                time = tempTime,
                                date = tempDate,
                                houseNo = tempHouseNo,
                                streetName = tempStreet,
                                barangay = tempBarangay
                            )
                        }
                        editingRequest = null
                        Toast.makeText(context, "Request updated", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("SAVE", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingRequest = null }) {
                        Text("CANCEL", color = Color.Gray)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White
            )
        }
    }
}

@Composable
fun RequestCard(deviceName: String, issue: String, date: String, onEdit: () -> Unit, onCancel: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = deviceName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = "Issue: $issue", fontSize = 14.sp, color = Color.DarkGray)
            Text(text = "Requested: $date", fontSize = 14.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButtonSmall(text = "EDIT", modifier = Modifier.weight(1f), onClick = onEdit)
                OutlinedButtonSmall(text = "CANCEL", modifier = Modifier.weight(1f), onClick = onCancel)
            }
        }
    }
}

@Composable
fun TabButtonCompact(
    text: String, 
    isSelected: Boolean, 
    modifier: Modifier = Modifier, 
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(
                BorderStroke(1.dp, if (isSelected) Color.Black else Color.Gray), 
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text, 
            fontSize = 14.sp, 
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun OutlinedButtonSmall(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(BorderStroke(1.dp, Color.Gray), RoundedCornerShape(10.dp))
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
