package com.uvijekzedni.app.data.repository

import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import com.uvijekzedni.app.data.model.Post
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PostRepository {
    private val db = Firebase.firestore
    private val storage = Firebase.storage

    fun getPosts(): Flow<List<Post>> = callbackFlow {
        val listener = db.collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val posts = snapshot?.documents?.mapNotNull {
                    it.toObject(Post::class.java)?.copy(id = it.id)
                } ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createPost(
        title: String,
        content: String,
        imageBytes: ByteArray?,
        authorName: String
    ): Result<Unit> {
        return try {
            var imageUrl = ""
            if (imageBytes != null) {
                val ref = storage.reference.child("posts/${UUID.randomUUID()}.jpg")
                ref.putBytes(imageBytes).await()
                imageUrl = ref.downloadUrl.await().toString()
            }
            val post = Post(
                title = title,
                content = content,
                imageUrl = imageUrl,
                authorName = authorName,
                createdAt = System.currentTimeMillis()
            )
            db.collection("posts").add(post).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        return try {
            db.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
