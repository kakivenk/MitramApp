package com.example.mitram

import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import com.google.firebase.functions.HttpsCallableResult
import kotlinx.coroutines.tasks.await
import okhttp3.* // Keep the OkHttp imports if used elsewhere in the file.
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName

// Data classes for various app features

data class Contact(
    var id: String = "",
    var name: String = "",
    var role: String = "",
    var phone: String = "",
    var email: String = ""
)

data class AppEvent(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val timestamp: Long = 0L
)

data class Club(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val members: List<CoreMember> = emptyList()
)

data class Update(
    val id: String = "",
    val content: String = "",
    val timestamp: Long = 0L,
    var isRead: Boolean = false
)

data class CoreMember(val name: String = "", val contact: String = "")

data class LostFoundItem(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val contactInfo: String = "",
    val description: String = "",
    val userId: String = "",
    val type: String = "",
    val dateReported: String = "",
    val timestamp: Long = 0,
    val collected: Boolean = false,
    val collectedTimestamp: Long? = null,
    val imageUrl: String? = null
)

data class User(
    val studentId: String = "",
    val name: String = "",
    val program: String = "",
    val hostel: String = "",
    val currentMess: String = "",
    val phone: String = "",
    val role: String = "user",
    val profileImageUrl: String? = null,
    val isMessSetInitially: Boolean = false
)

data class Complaint(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    var status: String = "Pending",
    val date: String = "",
    val resolvedTimestamp: Long? = null,
    val timestamp: Long = 0L
)

data class Professor(
    @get:Exclude @set:Exclude
    var id: String = "",
    val name: String = "",
    val department: String = "",
    val designation: String = "",
    val building: String = "",
    val roomNumber: String = "",
    // Fix: Explicitly tell Firestore to use the field name "isAvailable"
    @get:PropertyName("isAvailable")
    val isAvailable: Boolean = false
)

class FirestoreManager {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val TWO_DAYS_IN_MS = 2 * 24 * 60 * 60 * 1000L
    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }
    private val storageRef: StorageReference by lazy { storage.reference }
    private val firestore = FirebaseFirestore.getInstance()

    // --- You are keeping old properties that are no longer needed. Remove these. ---
    // private val okHttpClient = OkHttpClient()
    // private val fcmServerKey = "BAIKbQ_Xsy_CsVNQpaOm14VjcaQeDHJzJ1vC77EQDQ-k2_2mhGxn-u9QObD4LVbyPJ6iw2mie66ENdrEjxM8AWI"
    // The above lines are removed because they are only for direct API calls.
    // The OkHttp imports are kept in case they are used elsewhere in your file.

    // --- Contacts Operations (with real-time listener) ---
    fun getContactsRealtime(): Flow<List<Contact>> = callbackFlow {
        val contactsCollection = db.collection("contacts")
        val subscription = contactsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val contactsList = snapshot.documents.mapNotNull { document ->
                    document.toObject(Contact::class.java)?.copy(id = document.id)
                }
                trySend(contactsList).isSuccess
            }
        }
        awaitClose { subscription.remove() }
    }

    suspend fun addContact(contact: Contact) {
        try {
            val docRef = db.collection("contacts").document()
            docRef.set(contact.copy(id = docRef.id)).await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding contact", e)
            throw e
        }
    }

    suspend fun updateContact(contact: Contact) {
        try {
            if (contact.id.isNotEmpty()) {
                db.collection("contacts").document(contact.id).set(contact).await()
                Log.d("FirestoreManager", "Contact ${contact.id} updated.")
            } else {
                Log.e("FirestoreManager", "Contact ID is missing for update")
                throw IllegalArgumentException("Contact ID cannot be empty for update operation.")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating contact", e)
            throw e
        }
    }

    suspend fun deleteContact(contactId: String) {
        try {
            db.collection("contacts").document(contactId).delete().await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting contact", e)
            throw e
        }
    }

    // --- Updates Operations (with real-time listener) ---
    fun getUpdatesRealtime(): Flow<List<Update>> = callbackFlow {
        val updatesCollection = db.collection("updates").orderBy("timestamp", Query.Direction.DESCENDING)
        val subscription = updatesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val updatesList = snapshot.documents.mapNotNull { document ->
                    document.toObject(Update::class.java)?.copy(id = document.id)
                }
                trySend(updatesList).isSuccess
            }
        }
        awaitClose { subscription.remove() }
    }

    fun getReadUpdateIdsRealtime(userId: String): Flow<List<String>> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        val readUpdatesCollection = db.collection("users").document(userId).collection("readUpdates")
        val subscription = readUpdatesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val readIds = snapshot.documents.mapNotNull { it.id }
                trySend(readIds).isSuccess
            }
        }
        awaitClose { subscription.remove() }
    }

    suspend fun addUpdate(update: Update) {
        try {
            val docRef = db.collection("updates").document()
            docRef.set(update.copy(id = docRef.id)).await()
            // The call to the cloud function is now removed.
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding update", e)
        }
    }

    private suspend fun callCloudFunction(content: String) {
        try {
            val data = hashMapOf("content" to content)
            val result = Firebase.functions
                .getHttpsCallable("sendUpdateNotification")
                .call(data)
                .await()

            Log.d("CloudFunctions", "Notification Cloud Function result: ${result.data}")
        } catch (e: Exception) {
            Log.e("CloudFunctions", "Error calling cloud function: ${e.message}", e)
        }
    }

    suspend fun markUpdateAsRead(userId: String, updateId: String) {
        if (userId.isEmpty() || updateId.isEmpty()) return
        try {
            db.collection("users").document(userId).collection("readUpdates").document(updateId).set(mapOf("readAt" to System.currentTimeMillis())).await()
            Log.d("FirestoreManager", "Update $updateId marked as read for user $userId.")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error marking update as read for user $userId", e)
        }
    }

    suspend fun updateUpdate(update: Update) {
        try {
            if (update.id.isNotEmpty()) {
                db.collection("updates").document(update.id).set(update).await()
                Log.d("FirestoreManager", "Update ${update.id} updated.")
            } else {
                Log.e("FirestoreManager", "Update ID is missing for update")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating update", e)
        }
    }

    suspend fun deleteUpdate(updateId: String) {
        try {
            db.collection("updates").document(updateId).delete().await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting update", e)
        }
    }

    // --- Events Operations ---
    suspend fun getEvents(): List<AppEvent> {
        return try {
            val snapshot = db.collection("events")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject(AppEvent::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error getting events", e)
            emptyList()
        }
    }

    suspend fun addEvent(event: AppEvent) {
        try {
            val docRef = db.collection("events").document()
            val eventWithTimestamp = event.copy(
                id = docRef.id,
                timestamp = System.currentTimeMillis()
            )
            docRef.set(eventWithTimestamp).await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding event", e)
        }
    }

    suspend fun updateEvent(event: AppEvent) {
        try {
            if (event.id.isNotEmpty()) {
                val updatedEvent = event.copy(timestamp = System.currentTimeMillis())
                db.collection("events").document(event.id).set(updatedEvent).await()
            } else {
                Log.e("FirestoreManager", "Event ID is missing for update")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating event", e)
        }
    }

    suspend fun deleteEvent(eventId: String) {
        try {
            db.collection("events").document(eventId).delete().await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting event", e)
        }
    }

    // New: Function to fetch user role
    suspend fun fetchUserRole(): String {
        val userId = auth.currentUser?.uid ?: return "user"
        return try {
            val doc = db.collection("users").document(userId).get().await()
            doc.getString("role") ?: "user"
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error fetching user role", e)
            "user"
        }
    }

    // --- Clubs Operations ---
    suspend fun getClubs(): List<Club> {
        return try {
            val snapshot = db.collection("clubs").get().await()
            snapshot.documents.mapNotNull { document ->
                document.toObject(Club::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error getting clubs", e)
            emptyList()
        }
    }

    suspend fun addClub(club: Club) {
        try {
            val docRef = db.collection("clubs").document()
            docRef.set(club.copy(id = docRef.id)).await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding club", e)
        }
    }

    suspend fun updateClub(club: Club) {
        try {
            if (club.id.isNotEmpty()) {
                db.collection("clubs").document(club.id).set(club).await()
            } else {
                Log.e("FirestoreManager", "Club ID is missing for update")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating club", e)
        }
    }

    suspend fun deleteClub(clubId: String) {
        try {
            db.collection("clubs").document(clubId).delete().await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting club", e)
        }
    }

    // --- Activities Operations ---
    suspend fun getActivities(): List<ClubActivity> {
        return try {
            val snapshot = db.collection("activities").get().await()
            snapshot.documents.mapNotNull { document ->
                document.toObject(ClubActivity::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error getting activities", e)
            emptyList()
        }
    }

    suspend fun addActivity(activity: ClubActivity) {
        try {
            val docRef = db.collection("activities").document()
            docRef.set(activity.copy(id = docRef.id)).await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding activity", e)
        }
    }

    suspend fun updateActivity(activity: ClubActivity) {
        try {
            if (activity.id.isNotEmpty()) {
                db.collection("activities").document(activity.id).set(activity).await()
            } else {
                Log.e("FirestoreManager", "Activity ID is missing for update")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating activity", e)
        }
    }

    suspend fun deleteActivity(activityId: String) {
        try {
            db.collection("activities").document(activityId).delete().await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting activity", e)
        }
    }

    // NEW: Fetch all Gallery Events (Folders)
    suspend fun getGalleryEvents(): List<GalleryEvent> {
        return try {
            val snapshot = db.collection("galleryEvents").orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING).get().await()
            snapshot.documents.mapNotNull { document ->
                document.toObject(GalleryEvent::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error getting gallery events", e)
            emptyList()
        }
    }

    suspend fun addGalleryEvent(event: GalleryEvent): String {
        return try {
            val docRef = db.collection("galleryEvents").document()
            docRef.set(event.copy(id = docRef.id, timestamp = System.currentTimeMillis())).await()
            docRef.id
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding gallery event", e)
            throw e
        }
    }

    suspend fun getImagesForEvent(eventId: String): List<GalleryImage> {
        return try {
            val snapshot = db.collection("galleryImages")
                .whereEqualTo("eventId", eventId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get().await()
            snapshot.documents.mapNotNull { document ->
                document.toObject(GalleryImage::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error getting event images for $eventId", e)
            emptyList()
        }
    }

    suspend fun addGalleryImage(image: GalleryImage) {
        try {
            val docRef = db.collection("galleryImages").document()
            // Using set() with the data class ensures all fields are correctly mapped
            docRef.set(image.copy(id = docRef.id, timestamp = Timestamp.now())).await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding gallery image", e)
            throw e
        }
    }

    suspend fun deleteGalleryImage(imageId: String) {
        try {
            db.collection("galleryImages").document(imageId).delete().await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting gallery image", e)
            throw e
        }
    }

    suspend fun deleteGalleryEvent(eventId: String) {
        try {
            val imageSnapshot = db.collection("galleryImages")
                .whereEqualTo("eventId", eventId)
                .get().await()
            imageSnapshot.documents.forEach { it.reference.delete().await() }

            db.collection("galleryEvents").document(eventId).delete().await()
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting gallery event and images", e)
            throw e
        }
    }



    // --- User Profile Operations ---
    suspend fun getUserProfile(userId: String): User? {
        return try {
            val document = db.collection("users").document(userId).get().await()
            document.toObject(User::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error fetching user profile for $userId", e)
            null
        }
    }

    suspend fun updateUserProfile(userId: String, updates: Map<String, Any>) {
        try {
            db.collection("users").document(userId).update(updates).await()
            Log.d("FirestoreManager", "User profile for $userId updated successfully.")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating user profile for $userId", e)
        }
    }

    suspend fun uploadProfileImage(imageUri: Uri, userId: String): String? {
        val storageRef = storage.reference
        val imageRef = storageRef.child("profile_pictures/$userId")
        return try {
            imageRef.putFile(imageUri).await()
            val downloadUrl = imageRef.downloadUrl.await().toString()
            Log.d("FirestoreManager", "Profile picture uploaded successfully: $downloadUrl")
            downloadUrl
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error uploading profile picture", e)
            null
        }
    }

    fun fetchUserRole(onResult: (String) -> Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            db.collection("users").document(currentUser.uid)
                .get()
                .addOnSuccessListener { document ->
                    val role = document.getString("role") ?: "user"
                    onResult(role)
                }
                .addOnFailureListener {
                    onResult("user")
                }
        } else {
            onResult("user")
        }
    }

    // --- Complaints Operations ---
    suspend fun addComplaint(complaint: Complaint) {
        val currentUserId = auth.currentUser?.uid ?: run {
            Log.e("FirestoreManager", "Error adding complaint: User not authenticated.")
            return
        }
        try {
            val docRef = db.collection("complaints").document()
            docRef.set(
                complaint.copy(
                    id = docRef.id,
                    userId = currentUserId,
                    date = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                    timestamp = System.currentTimeMillis()
                )
            ).await()
            Log.d("FirestoreManager", "Complaint added successfully with ID: ${docRef.id}")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding complaint", e)
        }
    }

    suspend fun updateComplaint(complaint: Complaint) {
        val currentUserId = auth.currentUser?.uid ?: run {
            Log.e("FirestoreManager", "Error updating complaint: User not authenticated.")
            return
        }
        try {
            val doc = db.collection("complaints").document(complaint.id).get().await()
            val existingComplaint = doc.toObject(Complaint::class.java)
            if (existingComplaint != null && existingComplaint.userId == currentUserId) {
                db.collection("complaints").document(complaint.id).set(complaint).await()
                Log.d("FirestoreManager", "Complaint ${complaint.id} updated successfully.")
            } else {
                Log.w("FirestoreManager", "User not authorized to update this complaint or complaint not found.")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating complaint", e)
        }
    }

    suspend fun deleteComplaint(complaintId: String) {
        val currentUserId = auth.currentUser?.uid ?: run {
            Log.e("FirestoreManager", "Error deleting complaint: User not authenticated.")
            return
        }
        try {
            val doc = db.collection("complaints").document(complaintId).get().await()
            val existingComplaint = doc.toObject(Complaint::class.java)
            if (existingComplaint != null && existingComplaint.userId == currentUserId) {
                db.collection("complaints").document(complaintId).delete().await()
                Log.d("FirestoreManager", "Complaint $complaintId deleted successfully.")
            } else {
                Log.w("FirestoreManager", "User not authorized to delete this complaint or complaint not found.")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting complaint", e)
        }
    }

    suspend fun updateComplaintStatus(complaintId: String, newStatus: String) {
        try {
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus
            )
            if (newStatus == "Resolved") {
                updates["resolvedTimestamp"] = System.currentTimeMillis()
            } else {
                updates["resolvedTimestamp"] = FieldValue.delete()
            }
            db.collection("complaints").document(complaintId).update(updates).await()
            Log.d("FirestoreManager", "Complaint $complaintId status updated to $newStatus.")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating complaint status", e)
        }
    }

    fun getComplaintsRealtime(): Flow<List<Complaint>> = callbackFlow {
        val complaintsCollection = db.collection("complaints").orderBy("timestamp", Query.Direction.DESCENDING)
        val subscription = complaintsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val now = System.currentTimeMillis()
                val complaintsList = snapshot.documents.mapNotNull { document ->
                    document.toObject(Complaint::class.java)?.copy(id = document.id)
                }.filter { complaint ->
                    !(complaint.status == "Resolved" && (now - (complaint.resolvedTimestamp ?: 0)) > TWO_DAYS_IN_MS)
                }
                trySend(complaintsList).isSuccess
            }
        }
        awaitClose { subscription.remove() }
    }

    suspend fun addLostFoundItem(item: LostFoundItem) {
        val currentUserId = auth.currentUser?.uid ?: run {
            Log.e("FirestoreManager", "Error adding item: User not authenticated.")
            return
        }
        try {
            db.collection("lost_and_found").document(item.id).set(
                item.copy(
                    userId = currentUserId,
                    timestamp = System.currentTimeMillis(),
                    dateReported = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                    collected = false,
                    collectedTimestamp = null
                )
            ).await()
            Log.d("FirestoreManager", "Lost/Found item added successfully with ID: ${item.id}")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding lost/found item", e)
        }
    }

    suspend fun updateLostFoundItem(item: LostFoundItem) {
        val currentUserId = auth.currentUser?.uid ?: run {
            Log.e("FirestoreManager", "Error updating item: User not authenticated.")
            return
        }
        try {
            val doc = db.collection("lost_and_found").document(item.id).get().await()
            val existingItem = doc.toObject(LostFoundItem::class.java)
            if (existingItem != null && existingItem.userId == currentUserId && !existingItem.collected) {
                db.collection("lost_and_found").document(item.id).set(item).await()
                Log.d("FirestoreManager", "Lost/Found item ${item.id} updated successfully.")
            } else {
                Log.w("FirestoreManager", "User not authorized to update this item, or item already collected.")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating lost/found item", e)
        }
    }

    suspend fun deleteLostFoundItem(itemId: String) {
        val currentUserId = auth.currentUser?.uid ?: run {
            Log.e("FirestoreManager", "Error deleting item: User not authenticated.")
            return
        }
        try {
            val doc = db.collection("lost_and_found").document(itemId).get().await()
            val existingItem = doc.toObject(LostFoundItem::class.java)
            if (existingItem != null && existingItem.userId == currentUserId) {
                deleteImage(existingItem.imageUrl)
                db.collection("lost_and_found").document(itemId).delete().await()
                Log.d("FirestoreManager", "Lost/Found item $itemId deleted successfully.")
            } else {
                Log.w("FirestoreManager", "User not authorized to delete this item.")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting lost/found item", e)
        }
    }

    fun getLostFoundItemsRealtime(): Flow<List<LostFoundItem>> = callbackFlow {
        val itemsCollection = db.collection("lost_and_found").orderBy("timestamp", Query.Direction.DESCENDING)
        val subscription = itemsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val now = System.currentTimeMillis()
                val itemsList = snapshot.documents.mapNotNull { document ->
                    document.toObject(LostFoundItem::class.java)?.copy(id = document.id)
                }.filter { item ->
                    !(item.collected && (now - (item.collectedTimestamp ?: 0)) > TWO_DAYS_IN_MS)
                }
                trySend(itemsList).isSuccess
            }
        }
        awaitClose { subscription.remove() }
    }

    suspend fun updateLostFoundItemStatus(itemId: String, isCollected: Boolean) {
        val currentUserId = auth.currentUser?.uid ?: run {
            Log.e("FirestoreManager", "Error updating status: User not authenticated.")
            return
        }
        try {
            val doc = db.collection("lost_and_found").document(itemId).get().await()
            val existingItem = doc.toObject(LostFoundItem::class.java)
            if (existingItem != null && existingItem.userId == currentUserId) {
                val updates = mutableMapOf<String, Any>()
                updates["collected"] = isCollected
                updates["collectedTimestamp"] = if (isCollected) System.currentTimeMillis() else FieldValue.delete()

                db.collection("lost_and_found").document(itemId).update(updates).await()
                Log.d("FirestoreManager", "Lost/Found item $itemId status updated to $isCollected.")
            } else {
                Log.w("FirestoreManager", "User not authorized to change the status of this item.")
            }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating lost/found item status", e)
        }
    }

    suspend fun uploadImage(imageUri: Uri, itemId: String? = null): String? {
        val uid = auth.currentUser?.uid ?: return null
        val imagePath = itemId?.let {
            "images/lost_and_found/$uid/$it"
        } ?: "images/lost_and_found/$uid/${UUID.randomUUID()}"

        val imageRef = storageRef.child(imagePath)
        return try {
            imageRef.putFile(imageUri).await()
            val downloadUrl = imageRef.downloadUrl.await().toString()
            Log.d("FirestoreManager", "Image uploaded successfully: $downloadUrl")
            downloadUrl
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error uploading image", e)
            null
        }
    }

    suspend fun deleteImage(imageUrl: String?) {
        if (imageUrl == null) return
        try {
            val imageRef = storage.getReferenceFromUrl(imageUrl)
            imageRef.delete().await()
            Log.d("FirestoreManager", "Image deleted successfully.")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting image", e)
        }
    }

    fun getProfessorsRealtime(): Flow<List<Professor>> = callbackFlow {
        val collection = firestore.collection("professors").orderBy("name")
        val subscription = collection.addSnapshotListener { snapshot, e ->
            if (e != null) {
                close(e)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val professors = snapshot.documents.map { doc ->
                    doc.toObject(Professor::class.java)?.copy(id = doc.id) ?: Professor()
                }
                trySend(professors)
            }
        }
        awaitClose { subscription.remove() }
    }

    suspend fun addProfessor(professor: Professor) {
        val newDocRef = firestore.collection("professors").document()
        val professorWithId = professor.copy(id = newDocRef.id)
        newDocRef.set(professorWithId).await()
    }

    suspend fun updateProfessor(professor: Professor) {
        firestore.collection("professors").document(professor.id).set(professor).await()
    }

    suspend fun deleteProfessor(professorId: String) {
        firestore.collection("professors").document(professorId).delete().await()
    }

    suspend fun toggleProfessorAvailability(professorId: String, isAvailable: Boolean) {
        // This is the CRITICAL function. It must use the correct field name.
        val updates = hashMapOf<String, Any>(
            "isAvailable" to isAvailable,
            // Keep this to clean up the legacy 'available' field if it exists
            "available" to FieldValue.delete()
        )

        firestore.collection("professors").document(professorId)
            .update(updates)
            .await()
    }

    private val FEEDBACK_COLLECTION = "feedback"

    suspend fun submitFeedback(title: String, description: String): Boolean {
        val userId = auth.currentUser?.uid ?: "anonymous"
        val userDoc = db.collection("users").document(userId).get().await()
        val studentId = userDoc.getString("studentId") ?: "N/A"
        val newFeedback = FeedbackItem(
            title = title,
            description = description,
            userId = userId,
            studentId = studentId,
            timestamp = System.currentTimeMillis()
        )
        return try {
            db.collection(FEEDBACK_COLLECTION).add(newFeedback).await()
            Log.d("FirestoreManager", "Feedback submitted successfully.")
            true
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error submitting feedback", e)
            false
        }
    }

    // This function is removed because it is no longer used.
    // private fun sendNotificationToAll(content: String) {
    //      //... old code ...
    // }
}