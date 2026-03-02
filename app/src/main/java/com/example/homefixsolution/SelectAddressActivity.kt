package com.example.homefixsolution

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
import androidx.lifecycle.lifecycleScope
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.launch

class SelectAddressActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFE9E9E9)) {
                    SelectAddressScreen()
                }
            }
        }
    }
}

@Composable
fun SelectAddressScreen() {
    val context = LocalContext.current
    var isMenuOpen by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedAddress by remember { mutableStateOf<SavedAddress?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color(0xFFE9E9E9),
            topBar = {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(56.dp).padding(2.dp), contentAlignment = Alignment.Center) {
                            Image(painter = painterResource(id = R.drawable.logo), contentDescription = "logo", modifier = Modifier.fillMaxSize())
                        }
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            modifier = Modifier.size(32.dp).clickable { isMenuOpen = true },
                            tint = Color.Black
                        )
                    }
                    Spacer(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFD1D1D1)))
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    text = "SELECT ADDRESS",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 32.dp, bottom = 24.dp)
                )

                if (AddressManager.savedAddresses.isEmpty()) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(text = "No saved addresses found. Please add one.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(AddressManager.savedAddresses) { address ->
                            SelectableAddressCard(
                                address = address,
                                isSelected = selectedAddress == address
                            ) {
                                selectedAddress = address
                            }
                        }
                    }
                }

                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth(0.8f).height(56.dp).padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.Black)
                ) {
                    Text(text = "ADD NEW ADDRESS", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { 
                        selectedAddress?.let { 
                            submitWithAddress(context, it)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(0.8f).height(56.dp).padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = selectedAddress != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        disabledContainerColor = Color.Gray
                    )
                ) {
                    Text(text = "SUBMIT", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { (context as? ComponentActivity)?.finish() },
                    modifier = Modifier.fillMaxWidth(0.8f).height(56.dp).padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                ) {
                    Text(text = "BACK", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (showAddDialog) {
            AddAddressDialog(onDismiss = { showAddDialog = false }) { newAddress ->
                AddressManager.savedAddresses.add(newAddress)
                selectedAddress = newAddress
                showAddDialog = false
            }
        }

        // Menu Overlay logic
        if (isMenuOpen) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { isMenuOpen = false }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(color = Color(0xFFE9E9E9).copy(alpha = 0.95f), shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)).statusBarsPadding().padding(bottom = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Start) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Menu", modifier = Modifier.size(36.dp).clickable { isMenuOpen = false }, tint = Color.White)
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
                    MenuLinkButton("Address Book") { 
                        isMenuOpen = false
                        context.startActivity(Intent(context, AddressBookActivity::class.java))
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
fun SelectableAddressCard(address: SavedAddress, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) Color(0xFF0052FF) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "${address.houseNo}, ${address.streetName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = address.barangay, fontSize = 14.sp, color = Color.Gray)
            if (address.additionalDetails.isNotEmpty()) {
                Text(text = address.additionalDetails, fontSize = 12.sp, color = Color.LightGray)
            }
        }
    }
}

private fun submitWithAddress(context: android.content.Context, address: SavedAddress) {
    val draft = RequestManager.currentDraftRequest
    if (draft == null) {
        Toast.makeText(context, "Error: No request data found.", Toast.LENGTH_SHORT).show()
        return
    }

    val currentUser = FirebaseAuth.getInstance().currentUser
    if (currentUser == null) {
        Toast.makeText(context, "User not authenticated", Toast.LENGTH_SHORT).show()
        return
    }

    // Update draft just in case
    draft.houseNo = address.houseNo
    draft.streetName = address.streetName
    draft.barangay = address.barangay
    draft.additionalDetails = address.additionalDetails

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
        requestMode = "home-service",
        status = "pending",
        location = RequestLocation(
            houseUnit = address.houseNo,
            streetName = address.streetName,
            barangay = address.barangay,
            additionalDetails = address.additionalDetails,
            city = "Manila",
            isStoreVisit = false
        )
    )

    (context as? ComponentActivity)?.lifecycleScope?.launch {
        val result = UserRepository.addBookingRequest(booking)
        if (result.isSuccess) {
            RequestManager.pendingRequests.add(draft)
            RequestManager.currentDraftRequest = null
            
            // Trigger notification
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
