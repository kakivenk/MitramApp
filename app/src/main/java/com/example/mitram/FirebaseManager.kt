package com.example.mitram

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.google.firebase.Timestamp
import kotlinx.coroutines.tasks.await


/**
 * A singleton object to handle all Firebase Authentication and Firestore operations.
 */
object FirebaseManager {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { Firebase.firestore }


    suspend fun signInWithEmail(email: String, password: String): Pair<Boolean, String> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            Pair(true, "Login successful")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Pair(false, "Invalid credentials. Please check your email and password.")
        } catch (e: Exception) {
            Log.e("FirebaseManager", "Sign-in failed", e)
            Pair(false, "Login failed: ${e.message}")
        }
    }

    suspend fun checkIfUserExists(studentId: String, email: String): Boolean {
        val db = FirebaseFirestore.getInstance()

        try {
            // Check for studentId existence
            val studentIdQuery = db.collection("users")
                .whereEqualTo("studentId", studentId)
                .get()
                .await()
            if (!studentIdQuery.isEmpty) {
                return true
            }

            // Check for email existence
            val emailQuery = db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .await()
            if (!emailQuery.isEmpty) {
                return true
            }

            return false
        } catch (e: Exception) {
            println("Error checking user existence: ${e.message}")
            // In case of an error, assume the user might exist to prevent duplicate accounts
            return true
        }
    }

    suspend fun registerWithEmail(
        email: String,
        password: String,
        studentId: String
    ): Pair<Boolean, String> {
        Log.d("FirebaseManager", "Attempting to register: $email")

        val db = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()

        try {
            // Step 1: Check if a user with the same studentId or email already exists in Firestore
            val studentIdQuery = db.collection("users")
                .whereEqualTo("studentId", studentId)
                .get()
                .await()

            if (!studentIdQuery.isEmpty) {
                return Pair(false, "A user with this Student ID already exists.")
            }

            val emailQuery = db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .await()

            if (!emailQuery.isEmpty) {
                return Pair(false, "A user with this Email already exists.")
            }

            // Step 2: Proceed with Firebase Auth registration
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()

            val user = authResult.user
            if (user != null) {
                val userMap = hashMapOf(
                    "email" to email,
                    "studentId" to studentId,
                    "role" to "user"
                )
                db.collection("users").document(user.uid).set(userMap).await()
                Log.d(
                    "FirebaseManager",
                    "User data saved to Firestore for UID: ${user.uid} with role: user"
                )
            }

            Log.d("FirebaseManager", "Registration successful. UID: ${authResult.user?.uid}")
            return Pair(true, "Registration successful")
        } catch (e: FirebaseAuthWeakPasswordException) {
            return Pair(false, "Password is too weak. Use at least 6 characters.")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            return Pair(false, "Invalid email format.")
        } catch (e: FirebaseAuthUserCollisionException) {
            return Pair(false, "A user with this email already exists.")
        } catch (e: Exception) {
            Log.e("FirebaseManager", "Registration failed", e)
            return Pair(false, "Registration failed: ${e.message}")
        }
    }

    suspend fun sendPasswordResetEmail(email: String): Pair<Boolean, String> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Pair(true, "Password reset email sent. Please check your inbox.")
        } catch (e: Exception) {
            Log.e("FirebaseManager", "Password reset failed", e)
            Pair(false, "Failed to send reset email. Please check your email address.")
        }
    }

    suspend fun getUserRole(): String {
        val uid = auth.currentUser?.uid ?: return "user"
        return try {
            val document = db.collection("users").document(uid).get().await()
            document.getString("role") ?: "user"
        } catch (e: Exception) {
            Log.e("FirebaseManager", "Failed to get user role", e)
            "user"
        }
    }
}