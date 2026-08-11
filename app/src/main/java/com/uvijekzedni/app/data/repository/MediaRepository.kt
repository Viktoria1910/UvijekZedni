package com.uvijekzedni.app.data.repository

import android.content.ContentResolver
import android.net.Uri
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import com.uvijekzedni.app.data.model.MediaItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MediaRepository {
    private val db = Firebase.firestore
    private val storage = Firebase.storage

    fun getMediaItems(): Flow<List<MediaItem>> = callbackFlow {
        val listener = db.collection("media")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val items = snapshot?.documents?.mapNotNull {
                    it.toObject(MediaItem::class.java)?.copy(id = it.id)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    suspend fun uploadMedia(
        uri: Uri,
        title: String,
        type: String,
        uploaderName: String,
        contentResolver: ContentResolver
    ): Result<Unit> {
        return try {
            val ext = if (type == "image") "jpg" else "mp4"
            val ref = storage.reference.child("media/${UUID.randomUUID()}.$ext")
            val bytes = contentResolver.openInputStream(uri)?.readBytes()
                ?: return Result.failure(Exception("Nije moguće pročitati datoteku"))
            ref.putBytes(bytes).await()
            val url = ref.downloadUrl.await().toString()
            val item = MediaItem(
                title = title,
                url = url,
                type = type,
                uploaderName = uploaderName,
                createdAt = System.currentTimeMillis()
            )
            db.collection("media").add(item).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMedia(mediaId: String): Result<Unit> {
        return try {
            db.collection("media").document(mediaId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
