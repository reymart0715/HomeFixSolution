package com.example.homefixsolution

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class UserProfile(
    @DocumentId val uid: String = "",
    val email: String = "",
    val role: String = "customer",
    @get:PropertyName("first_name") @set:PropertyName("first_name") var firstName: String? = null,
    @get:PropertyName("middle_name") @set:PropertyName("middle_name") var middleName: String? = null,
    @get:PropertyName("last_name") @set:PropertyName("last_name") var lastName: String? = null,
    var birthdate: String? = null,
    @get:PropertyName("mobile_e164") @set:PropertyName("mobile_e164") var mobileE164: String? = null,
    var isVerified: Boolean = false,
    var emailVerified: Boolean = false,
    var mobileVerified: Boolean = false,
    var isActive: Boolean = true,
    var createdAt: Timestamp? = null,
    var updatedAt: Timestamp? = null
)

data class AddressRecord(
    @DocumentId val addressId: String = "",
    var houseUnit: String = "",
    var streetName: String = "",
    var barangay: String = "",
    var additionalDetails: String? = null,
    var createdAt: Timestamp? = null,
    var updatedAt: Timestamp? = null
)

data class MediaItem(
    val name: String = "",
    val type: String = "",
    val size: Long = 0,
    val dataUrl: String = ""
)

data class RequestLocation(
    val addressId: String? = null,
    val houseUnit: String = "",
    val streetName: String = "",
    val barangay: String = "",
    val additionalDetails: String? = null,
    val city: String = "Manila",
    val isStoreVisit: Boolean = false
)

data class BookingRecord(
    // Removed @DocumentId to ensure requestId is written to Firestore if needed, 
    // or rely on explicit ID setting.
    // Keeping it simple: Allow manual setting.
    val requestId: String = "",
    val customerId: String = "",
    val bookingType: String = "", // "appointment" | "technician"
    val serviceType: String = "",
    val category: String = "",
    val serviceName: String = "",
    val appointmentRequired: Boolean = false,
    val issue: String = "",
    val description: String = "",
    val deviceType: String = "",
    val preferredSchedule: String = "",
    val preferred_datetime: String = "",
    val requestMode: String = "", // "drop-off-store" | "home-service"
    var status: String = "pending",
    val location: RequestLocation? = null,
    val media: List<MediaItem> = emptyList(),
    val createdAt: Timestamp? = null,
    var cancelledAt: Timestamp? = null
)
