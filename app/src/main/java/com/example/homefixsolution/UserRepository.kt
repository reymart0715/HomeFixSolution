package com.example.homefixsolution

import com.google.firebase.Timestamp
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.tasks.await

object UserRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun createUserWithEmail(email: String, password: String, profile: UserProfile): Result<String> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("Failed to get UID")
            
            val finalProfile = profile.copy(
                uid = uid,
                email = email,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            
            db.collection("users").document(uid).set(finalProfile).await()
            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserById(uid: String): Result<UserProfile?> {
        return try {
            val snapshot: DocumentSnapshot = db.collection("users").document(uid).get().await()
            Result.success(snapshot.toObject(UserProfile::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserByEmail(email: String): Result<UserProfile?> {
        return try {
            val query: QuerySnapshot = db.collection("users").whereEqualTo("email", email).limit(1).get().await()
            Result.success(query.documents.firstOrNull()?.toObject(UserProfile::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(uid: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            val finalUpdates = updates.toMutableMap()
            finalUpdates["updatedAt"] = Timestamp.now()
            db.collection("users").document(uid).update(finalUpdates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveAddress(userId: String, address: AddressRecord): Result<String> {
        return try {
            val collection = db.collection("users").document(userId).collection("addresses")
            val docRef = if (address.addressId.isEmpty()) collection.document() else collection.document(address.addressId)
            
            val finalAddress = address.copy(
                createdAt = address.createdAt ?: Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            
            docRef.set(finalAddress).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAddresses(userId: String): Result<List<AddressRecord>> {
        return try {
            val snapshot: QuerySnapshot = db.collection("users").document(userId).collection("addresses").get().await()
            Result.success(snapshot.toObjects(AddressRecord::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAddress(userId: String, addressId: String, address: AddressRecord): Result<Unit> {
        return try {
            val finalAddress = address.toMutableMap().apply {
                this["updatedAt"] = Timestamp.now()
            }
            db.collection("users").document(userId).collection("addresses").document(addressId).update(finalAddress).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(userId: String, addressId: String): Result<Unit> {
        return try {
            db.collection("users").document(userId).collection("addresses").document(addressId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<String> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(authResult.user?.uid ?: throw Exception("Failed to get UID"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun sendEmailVerification(): Result<Unit> {
        return try {
            auth.currentUser?.sendEmailVerification()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isEmailSignInLink(link: String): Boolean = auth.isSignInWithEmailLink(link)
    
    suspend fun sendSignInLinkToEmail(email: String): Result<Unit> {
        return try {
            val actionCodeSettings = ActionCodeSettings.newBuilder()
                .setUrl("https://homefixsolution.page.link/verify?email=$email")
                .setHandleCodeInApp(true)
                .setAndroidPackageName(
                    "com.example.homefixsolution",
                    true, 
                    "12"    
                )
                .build()
            auth.sendSignInLinkToEmail(email, actionCodeSettings).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeEmailSignInLink(email: String, link: String): Result<Unit> {
        return try {
            auth.signInWithEmailLink(email, link).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addBookingRequest(booking: BookingRecord): Result<String> {
        return try {
            val docRef = db.collection("requests").document()
            // Manually copying to ensure the ID matches the document ID.
            // Since we removed @DocumentId, this field will be written to the document.
            // This is safer for data integrity if @DocumentId annotation was causing issues.
            val finalBooking = booking.copy(
                requestId = docRef.id,
                createdAt = Timestamp.now()
            )
            docRef.set(finalBooking).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBookingsForUser(customerId: String): Result<List<BookingRecord>> {
        return try {
            val snapshot: QuerySnapshot = db.collection("requests").whereEqualTo("customerId", customerId).get().await()
            Result.success(snapshot.toObjects(BookingRecord::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelBookingRequest(requestId: String, customerId: String): Result<Unit> {
        return try {
            val docRef = db.collection("requests").document(requestId)
            val snapshot: DocumentSnapshot = docRef.get().await()
            val request = snapshot.toObject(BookingRecord::class.java)
            
            if (request?.customerId == customerId && request?.status == "pending") {
                docRef.update(mapOf(
                    "status" to "cancelled",
                    "cancelledAt" to Timestamp.now()
                )).await()
                Result.success(Unit)
            } else {
                Result.failure(Exception("Cannot cancel non-pending or unauthorized request"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

fun AddressRecord.toMutableMap(): MutableMap<String, Any> {
    return mutableMapOf(
        "houseUnit" to houseUnit,
        "streetName" to streetName,
        "barangay" to barangay,
        "additionalDetails" to (additionalDetails ?: "")
    )
}
