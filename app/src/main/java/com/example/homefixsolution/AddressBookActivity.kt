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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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

class AddressBookActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeFixSolutionTheme {
                MainScaffold(currentScreen = "Address", showBottomBar = false) { paddingValues: PaddingValues ->
                    AddressBookScreen(paddingValues)
                }
            }
        }
    }
}

@Composable
fun AddressBookScreen(paddingValues: PaddingValues) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingAddress by remember { mutableStateOf<SavedAddress?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "ADDRESS BOOK",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black,
            modifier = Modifier.padding(top = 32.dp, bottom = 24.dp)
        )

        if (AddressManager.savedAddresses.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(text = "No saved addresses found", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(AddressManager.savedAddresses) { address: SavedAddress ->
                    AddressCard(
                        address = address,
                        onEdit = { editingAddress = address },
                        onDelete = { AddressManager.savedAddresses.remove(address) }
                    )
                }
            }
        }

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth(0.8f).height(56.dp).padding(bottom = 12.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text(text = "ADD NEW ADDRESS", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = { (context as? ComponentActivity)?.finish() },
            modifier = Modifier.fillMaxWidth(0.8f).height(56.dp).padding(bottom = 12.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
        ) {
            Text(text = "BACK", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showAddDialog) {
        AddAddressDialog(onDismiss = { showAddDialog = false }) { newAddress: SavedAddress ->
            AddressManager.savedAddresses.add(newAddress)
            showAddDialog = false
        }
    }

    editingAddress?.let { address: SavedAddress ->
        EditAddressDialog(
            address = address,
            onDismiss = { editingAddress = null },
            onUpdate = { updatedAddress: SavedAddress ->
                val index = AddressManager.savedAddresses.indexOf(address)
                if (index != -1) {
                    AddressManager.savedAddresses[index] = updatedAddress
                }
                editingAddress = null
            }
        )
    }
}

@Composable
fun AddressCard(address: SavedAddress, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${address.houseNo}, ${address.streetName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = address.barangay, fontSize = 14.sp, color = Color.Gray)
                if (address.additionalDetails.isNotEmpty()) {
                    Text(text = address.additionalDetails, fontSize = 12.sp, color = Color.LightGray)
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray)
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                }
            }
        }
    }
}

@Composable
fun AddAddressDialog(onDismiss: () -> Unit, onAdd: (SavedAddress) -> Unit) {
    val houseNo = remember { mutableStateOf("") }
    val streetName = remember { mutableStateOf("") }
    val selectedBarangay = remember { mutableStateOf("Select Barangay") }
    val additionalDetails = remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    val barangayOptions = listOf("Malate", "Ermita", "Paco", "Intramuros", "Santa Ana")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Address", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = houseNo.value, onValueChange = { houseNo.value = it }, label = { Text("House No.") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = streetName.value, onValueChange = { streetName.value = it }, label = { Text("Street Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedBarangay.value,
                        onValueChange = { },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        label = { Text("Barangay") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { dropdownExpanded = true })
                    DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                        barangayOptions.forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { selectedBarangay.value = option; dropdownExpanded = false })
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = additionalDetails.value, onValueChange = { additionalDetails.value = it }, label = { Text("Additional Details") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (houseNo.value.isNotBlank() && streetName.value.isNotBlank() && selectedBarangay.value != "Select Barangay") {
                    onAdd(SavedAddress(houseNo.value, streetName.value, selectedBarangay.value, additionalDetails.value))
                }
            }) {
                Text("ADD", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = Color.Gray)
            }
        }
    )
}

@Composable
fun EditAddressDialog(address: SavedAddress, onDismiss: () -> Unit, onUpdate: (SavedAddress) -> Unit) {
    val houseNo = remember { mutableStateOf(address.houseNo) }
    val streetName = remember { mutableStateOf(address.streetName) }
    val selectedBarangay = remember { mutableStateOf(address.barangay) }
    val additionalDetails = remember { mutableStateOf(address.additionalDetails) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    val barangayOptions = listOf("Malate", "Ermita", "Paco", "Intramuros", "Santa Ana")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Address", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = houseNo.value, onValueChange = { houseNo.value = it }, label = { Text("House No.") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = streetName.value, onValueChange = { streetName.value = it }, label = { Text("Street Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedBarangay.value,
                        onValueChange = { },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        label = { Text("Barangay") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { dropdownExpanded = true })
                    DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                        barangayOptions.forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { selectedBarangay.value = option; dropdownExpanded = false })
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = additionalDetails.value, onValueChange = { additionalDetails.value = it }, label = { Text("Additional Details") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (houseNo.value.isNotBlank() && streetName.value.isNotBlank() && selectedBarangay.value != "Select Barangay") {
                    onUpdate(SavedAddress(houseNo.value, streetName.value, selectedBarangay.value, additionalDetails.value))
                }
            }) {
                Text("SAVE", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = Color.Gray)
            }
        }
    )
}
