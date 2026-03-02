package com.example.homefixsolution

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.launch

class ConfirmRequestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFE9E9E9)) {
                    ConfirmRequestScreen()
                }
            }
        }
    }
}

@Composable
fun ConfirmRequestScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isMenuOpen by remember { mutableStateOf(false) }
    val request = RequestManager.currentDraftRequest

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color(0xFFE9E9E9),
            topBar = {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(56.dp).padding(2.dp), contentAlignment = Alignment.Center) {
                            Image(painter = painterResource(id = R.drawable.logo), contentDescription = "logo", modifier = Modifier.fillMaxSize())
                        }
                        Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu", modifier = Modifier.size(32.dp).clickable { isMenuOpen = true }, tint = Color.Black)
                    }
                    Spacer(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFD1D1D1)))
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Text(text = "CONFIRM REQUEST", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black, modifier = Modifier.padding(top = 32.dp, bottom = 24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(text = "Request Summary", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(bottom = 16.dp))
                        
                        SummaryItem(label = "Service Mode", value = request?.additionalDetails ?: "Not selected")
                        SummaryItem(label = "Category", value = request?.deviceName ?: "Not selected")
                        SummaryItem(label = "Issue", value = request?.issue ?: "No description")
                        SummaryItem(label = "Schedule", value = "${request?.date} at ${request?.time}")
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = { (context as? ComponentActivity)?.finish() },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("BACK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Button(
                        onClick = {
                            request?.let { draft ->
                                val currentUser = FirebaseAuth.getInstance().currentUser
                                if (currentUser == null) {
                                    Toast.makeText(context, "User not authenticated", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                
                                val booking = BookingRecord(
                                    customerId = currentUser.uid,
                                    bookingType = "technician", 
                                    serviceType = "Repair", 
                                    category = draft.deviceName,
                                    serviceName = "Repair ${draft.deviceName}",
                                    deviceType = draft.deviceName,
                                    issue = draft.issue,
                                    description = draft.issue,
                                    preferredSchedule = "${draft.date} ${draft.time}",
                                    preferred_datetime = "${draft.date} ${draft.time}",
                                    requestMode = if (draft.additionalDetails == "Home Service") "home-service" else "drop-off-store",
                                    status = "pending",
                                    location = if (draft.additionalDetails == "Home Service") {
                                        RequestLocation(
                                            houseUnit = draft.houseNo,
                                            streetName = draft.streetName,
                                            barangay = draft.barangay,
                                            additionalDetails = draft.additionalDetails,
                                            city = "Manila",
                                            isStoreVisit = false
                                        )
                                    } else {
                                        RequestLocation(isStoreVisit = true)
                                    }
                                )

                                coroutineScope.launch {
                                    val result = UserRepository.addBookingRequest(booking)
                                    if (result.isSuccess) {
                                        RequestManager.pendingRequests.add(draft)
                                        RequestManager.currentDraftRequest = null
                                        
                                        NotificationManager.addNotification(
                                            title = "Request Submitted",
                                            message = "Your request for ${draft.deviceName} is pending confirmation."
                                        )
                                        
                                        val intent = Intent(context, RequestSubmittedActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        context.startActivity(intent)
                                        (context as? ComponentActivity)?.finish()
                                    } else {
                                        val exception = result.exceptionOrNull()
                                        if (exception is FirebaseFirestoreException && exception.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                                            Toast.makeText(context, "Failed: Permission Denied. Check Firestore Rules.", Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "Failed to submit request: ${exception?.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("CONFIRM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (isMenuOpen) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { isMenuOpen = false }) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(color = Color(0xFFE9E9E9).copy(alpha = 0.95f), shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)).statusBarsPadding().padding(bottom = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Start) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(36.dp).clickable { isMenuOpen = false }, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    MenuLinkButton("Home") { 
                        isMenuOpen = false
                        context.startActivity(Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT })
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    MenuLinkButton("Manage Account") { 
                        isMenuOpen = false
                        context.startActivity(Intent(context, AccountInfoActivity::class.java))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    MenuLinkButton("About Page") { 
                        isMenuOpen = false
                        context.startActivity(Intent(context, AboutPageActivity::class.java))
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                    Button(onClick = { context.startActivity(Intent(context, LoginActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK }) }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red), shape = RoundedCornerShape(12.dp), modifier = Modifier.width(150.dp).height(50.dp)) {
                        Text("LOG OUT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(text = label, fontSize = 14.sp, color = Color.Gray)
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
    }
}
