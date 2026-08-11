package com.uvijekzedni.app.data.repository

import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.uvijekzedni.app.data.model.Notification
import kotlinx.coroutines.tasks.await

class NotificationRepository {
    private val db = Firebase.firestore
    private val notificationCollection = db.collection("notifications")

    suspend fun getNotifications(): Result<List<Notification>> {
        return try {
            val snapshot = notificationCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val notifications = snapshot.toObjects(Notification::class.java)
            Result.success(notifications)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createNotification(title: String, message: String, type: String): Result<Unit> {
        return try {
            val docRef = notificationCollection.document()
            val notification = Notification(
                id = docRef.id,
                title = title,
                message = message,
                type = type,
                createdAt = System.currentTimeMillis()
            )
            docRef.set(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(id: String): Result<Unit> {
        return try {
            notificationCollection.document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
