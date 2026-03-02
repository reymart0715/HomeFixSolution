package com.example.homefixsolution

import androidx.compose.runtime.mutableStateListOf

data class ServiceRequest(
    var id: String = "",
    var deviceName: String,
    var issue: String,
    var time: String,
    var date: String,
    var houseNo: String = "",
    var streetName: String = "",
    var barangay: String = "",
    var additionalDetails: String = "",
    var status: String = "pending"
)

data class SavedAddress(
    val houseNo: String,
    val streetName: String,
    val barangay: String,
    val additionalDetails: String
)

data class NotificationMessage(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    var isRead: Boolean = false
)

object RequestManager {
    val pendingRequests = mutableStateListOf<ServiceRequest>()
    val confirmedRequests = mutableStateListOf<ServiceRequest>()
    
    // Temporary storage for the request currently being built
    var currentDraftRequest: ServiceRequest? = null
}

object AddressManager {
    val savedAddresses = mutableStateListOf<SavedAddress>()
}

object NotificationManager {
    val notifications = mutableStateListOf<NotificationMessage>()
    
    fun addNotification(title: String, message: String) {
        notifications.add(0, NotificationMessage(
            id = java.util.UUID.randomUUID().toString(),
            title = title,
            message = message
        ))
    }
    
    val unreadCount: Int get() = notifications.count { !it.isRead }
}
