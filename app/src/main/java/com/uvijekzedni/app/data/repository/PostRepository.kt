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

    suspend fun getPostById(postId: String): Post? {
        return try {
            val doc = db.collection("posts").document(postId).get().await()
            doc.toObject(Post::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createPost(
        title: String,
        content: String,
        imageUrl: String,
        authorName: String
    ): Result<Unit> {
        return try {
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

    suspend fun updatePost(
        postId: String,
        title: String,
        content: String,
        imageUrl: String
    ): Result<Unit> {
        return try {
            val updates = mapOf(
                "title" to title,
                "content" to content,
                "imageUrl" to imageUrl
            )
            db.collection("posts").document(postId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCommentCount(postId: String, count: Int) {
        try {
            db.collection("posts").document(postId).update("commentCount", count).await()
        } catch (e: Exception) {
            // Silently fail, it will try again next time
        }
    }
}
