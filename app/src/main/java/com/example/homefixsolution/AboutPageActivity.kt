package com.example.homefixsolution

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homefixsolution.ui.theme.HomeFixSolutionTheme

class AboutPageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                MainScaffold(currentScreen = "About", showBottomBar = true) { paddingValues ->
                    AboutPageScreen(paddingValues)
                }
            }
        }
    }
}

@Composable
fun AboutPageScreen(paddingValues: PaddingValues) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Top Hero Section (Blue Box)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0052FF))
                    .padding(vertical = 32.dp, horizontal = 24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "HOMEFIXSOLUTION",
                        fontSize = 28.sp, // Reduced font size to prevent wrapping
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "HomeFixSolution is your trusted partner for fast, reliable, and affordable home repair services. From plumbing and electrical work to general handyman tasks, our certified professionals ensure every job is done right the first time. Book a service easily online, and enjoy peace of mind knowing your home is in expert hands.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { context.startActivity(Intent(context, ServiceModeActivity::class.java)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.wrapContentWidth()
                    ) {
                        Text("BOOK A SERVICE", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Middle Section (Store Appointment)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Not just home repairs at your doorstep — HomeFixSolution also lets you book appointments at our shop! Pick your preferred date and time for fast, reliable service, all scheduled conveniently online.",
                    fontSize = 16.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { context.startActivity(Intent(context, ServiceModeActivity::class.java)) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0052FF)),
                    shape = RoundedCornerShape(30.dp)
                ) {
                    Text("Book an Appointment Now", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Features Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "FEATURES",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0052FF),
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "HomeFixSolution is packed full of features",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black,
                    lineHeight = 30.sp,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Feature Grid (Mobile: 1 per row for better readability)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                FeatureCard("Job Management", "Book and manage requests quickly in one place.")
                FeatureCard("Certified Professionals", "Verified technicians ensure quality work every time.")
                FeatureCard("Real-time Notifications", "Stay updated with request status and service progress.")
                FeatureCard("Assign on the Go", "Fast task assignment and dispatch for urgent needs.")
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun FeatureCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, fontSize = 14.sp, color = Color.Gray, lineHeight = 20.sp, textAlign = TextAlign.Start)
        }
    }
}
