package com.example.homefixsolution

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppHeader(title: String = "HomeFixSolution") {
    Column(modifier = Modifier.statusBarsPadding()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "logo",
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A3A52)
            )
        }
        Spacer(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFD1D1D1)))
    }
}

@Composable
fun AppBottomNavigation(currentScreen: String) {
    val context = LocalContext.current
    var isMenuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Expanded Menu Bar
            if (isMenuExpanded) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .height(100.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MenuOptionItem(
                            iconRes = R.drawable.book,
                            label = "BOOK A REQUEST",
                            onClick = {
                                isMenuExpanded = false
                                context.startActivity(Intent(context, ServiceModeActivity::class.java))
                            }
                        )
                        MenuOptionItem(
                            iconRes = R.drawable.service,
                            label = "SERVICE HISTORY",
                            onClick = {
                                isMenuExpanded = false
                                context.startActivity(Intent(context, MyRequestActivity::class.java))
                            }
                        )
                        MenuOptionItem(
                            icon = Icons.Default.Place,
                            label = "ADDRESS BOOK",
                            onClick = {
                                isMenuExpanded = false
                                context.startActivity(Intent(context, AddressBookActivity::class.java))
                            }
                        )
                    }
                }
            }

            // Main Navigation Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Menu/Close Toggle
                    IconButton(onClick = { isMenuExpanded = !isMenuExpanded }) {
                        Icon(
                            imageVector = if (isMenuExpanded) Icons.Default.Close else Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color.Black,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // Home
                    IconButton(onClick = {
                        isMenuExpanded = false
                        if (currentScreen != "Home") {
                            context.startActivity(Intent(context, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                            })
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = if (currentScreen == "Home" && !isMenuExpanded) Color(0xFF0052FF) else Color.Black,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // Notice
                    IconButton(onClick = {
                        isMenuExpanded = false
                        if (currentScreen != "Notice") {
                            context.startActivity(Intent(context, NotificationsActivity::class.java))
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notice",
                            tint = if (currentScreen == "Notice" && !isMenuExpanded) Color(0xFF0052FF) else Color.Black,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // Manage/Settings (Now links to AboutPageActivity)
                    IconButton(onClick = {
                        isMenuExpanded = false
                        if (currentScreen != "About") {
                            context.startActivity(Intent(context, AboutPageActivity::class.java))
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "About",
                            tint = if (currentScreen == "About" && !isMenuExpanded) Color(0xFF0052FF) else Color.Black,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MenuOptionItem(
    iconRes: Int? = null,
    icon: ImageVector? = null,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(32.dp)
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.Black,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun MainScaffold(
    currentScreen: String,
    showBottomBar: Boolean = true,
    showHeader: Boolean = true,
    headerTitle: String = "HomeFixSolution",
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = { if (showHeader) AppHeader(title = headerTitle) },
        bottomBar = { if (showBottomBar) AppBottomNavigation(currentScreen) },
        containerColor = Color(0xFFE9E9E9),
        content = content
    )
}

@Composable
fun MenuLinkButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .height(60.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
        shape = RoundedCornerShape(30.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Text(text = text, color = Color(0xFF444444), fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}
