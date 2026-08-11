package com.uvijekzedni.app.data.repository

import android.content.ContentResolver
import android.net.Uri
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import com.uvijekzedni.app.data.model.Song
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class SongRepository {
    private val db = Firebase.firestore
    private val storage = Firebase.storage

    fun getSongs(): Flow<List<Song>> = callbackFlow {
        val listener = db.collection("songs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val songs = snapshot?.documents?.mapNotNull {
                    it.toObject(Song::class.java)?.copy(id = it.id)
                } ?: emptyList()
                trySend(songs)
            }
        awaitClose { listener.remove() }
    }

    suspend fun uploadSong(
        uri: Uri,
        title: String,
        artist: String,
        contentResolver: ContentResolver
    ): Result<Unit> {
        return try {
            val ref = storage.reference.child("songs/${UUID.randomUUID()}.mp3")
            val bytes = contentResolver.openInputStream(uri)?.readBytes()
                ?: return Result.failure(Exception("Nije moguće pročitati datoteku"))
            ref.putBytes(bytes).await()
            val url = ref.downloadUrl.await().toString()
            val song = Song(
                title = title,
                artist = artist,
                url = url,
                createdAt = System.currentTimeMillis()
            )
            db.collection("songs").add(song).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSong(songId: String): Result<Unit> {
        return try {
            db.collection("songs").document(songId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
