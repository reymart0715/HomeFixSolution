package com.example.homefixsolution

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // protected page check
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                MainScaffold(currentScreen = "Home") { paddingValues ->
                    HomeScreenContent(paddingValues)
                }
            }
        }
    }
}

@Composable
fun HomeScreenContent(paddingValues: PaddingValues) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    var recentRequests by remember { mutableStateOf<List<BookingRecord>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            val profileResult = UserRepository.getUserById(uid)
            userProfile = profileResult.getOrNull()
            
            val bookingsResult = UserRepository.getBookingsForUser(uid)
            recentRequests = bookingsResult.getOrNull() ?: emptyList()
        }
        isLoading = false
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF0052FF))
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Top
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Welcome ${userProfile?.firstName ?: "User"}!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0052FF))
                            .clickable {
                                context.startActivity(Intent(context, AccountInfoActivity::class.java))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val total = recentRequests.size
                val pending = recentRequests.count { it.status == "pending" }
                val confirmed = recentRequests.count { it.status == "confirmed" }
                val completed = recentRequests.count { it.status == "completed" }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(label = "Total Requests", value = total.toString(), modifier = Modifier.weight(1f))
                    StatCard(label = "Pending", value = pending.toString(), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(label = "Confirmed", value = confirmed.toString(), modifier = Modifier.weight(1f))
                    StatCard(label = "Completed", value = completed.toString(), modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Requests",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    
                    Button(
                        onClick = {
                            context.startActivity(Intent(context, ServiceModeActivity::class.java))
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0052FF)),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("+ New Request", fontSize = 12.sp, color = Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (recentRequests.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No recent requests", color = Color.Gray)
                        }
                    }
                }
            } else {
                items(recentRequests.take(5)) { request ->
                    RecentRequestItem(request)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun RecentRequestItem(request: BookingRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = request.deviceType, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = "${request.preferred_datetime}", fontSize = 11.sp, color = Color.Gray)
            }
            
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when(request.status) {
                    "pending" -> Color(0xFFFFF8E1)
                    "confirmed" -> Color(0xFFE8F5E9)
                    else -> Color(0xFFF5F5F5)
                },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = request.status.replaceFirstChar { it.uppercase() },
                    color = when(request.status) {
                        "pending" -> Color(0xFFFFA000)
                        "confirmed" -> Color(0xFF2E7D32)
                        else -> Color.Gray
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeFixSolutionTheme {
        MainScaffold(currentScreen = "Home") { paddingValues ->
            HomeScreenContent(paddingValues)
        }
    }
}
