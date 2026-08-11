package com.uvijekzedni.app.data.repository

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.uvijekzedni.app.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(private val context: Context) {

    private val auth = FirebaseAuth.getInstance()
    private val db = Firebase.firestore

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    fun getFirebaseUser(): FirebaseUser? = auth.currentUser

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: return Result.failure(Exception("Prijava neuspješna"))
            val doc = db.collection("users").document(uid).get().await()
            val user = doc.toObject(User::class.java)
                ?: return Result.failure(Exception("Korisnik nije pronađen"))
            _currentUser.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadCurrentUser(): User? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val doc = db.collection("users").document(uid).get().await()
            val user = doc.toObject(User::class.java)
            _currentUser.value = user
            user
        } catch (e: Exception) {
            null
        }
    }

    fun logout() {
        auth.signOut()
        _currentUser.value = null
    }

    suspend fun getAllUsers(): Result<List<User>> {
        return try {
            val snapshot = db.collection("users").get().await()
            val users = snapshot.toObjects(User::class.java)
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Nema prijavljenog korisnika"))
        return try {
            db.collection("users").document(uid).update("displayName", displayName).await()
            // Ažuriraj lokalni state
            _currentUser.value = _currentUser.value?.copy(displayName = displayName)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteUser(uid: String): Result<Unit> {
        return try {
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Koristi sekundarnu Firebase instancu kako admin ne bi bio odjavljen
    suspend fun createUser(
        email: String,
        password: String,
        displayName: String,
        role: String
    ): Result<Unit> {
        return try {
            val primaryOptions = FirebaseApp.getInstance().options
            val secondaryApp = FirebaseApp.getApps(context)
                .firstOrNull { it.name == "secondary_auth" }
                ?: FirebaseApp.initializeApp(context, primaryOptions, "secondary_auth")

            val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)
            val result = secondaryAuth.createUserWithEmailAndPassword(email, password).await()
            val newUid = result.user?.uid ?: throw Exception("Kreiranje korisnika neuspješno")

            val user = User(
                uid = newUid,
                email = email,
                displayName = displayName,
                role = role,
                createdAt = System.currentTimeMillis()
            )
            db.collection("users").document(newUid).set(user).await()
            secondaryAuth.signOut()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
