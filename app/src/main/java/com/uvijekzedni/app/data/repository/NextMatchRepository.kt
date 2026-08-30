package com.uvijekzedni.app.data.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.uvijekzedni.app.data.model.NextMatch
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NextMatchRepository {
    private val db = Firebase.firestore
    private val nextMatchDoc = db.collection("settings").document("next_match")

    fun getNextMatchFlow(): Flow<NextMatch?> = callbackFlow {
        val listener = nextMatchDoc.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val match = snapshot?.toObject(NextMatch::class.java)
            trySend(match)
        }
        awaitClose { listener.remove() }
    }

    suspend fun getNextMatch(): NextMatch? {
        return try {
            val doc = nextMatchDoc.get().await()
            doc.toObject(NextMatch::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateNextMatch(opponent: String, location: String, dateTime: String, homeLogoUrl: String, awayLogoUrl: String): Result<Unit> {
        return try {
            val current = getNextMatch()
            val nextMatch = NextMatch(
                opponent, 
                location, 
                dateTime, 
                homeLogoUrl, 
                awayLogoUrl, 
                current?.attendingUsers ?: emptyList(),
                System.currentTimeMillis()
            )
            nextMatchDoc.set(nextMatch).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleAttendance(userId: String): Result<Unit> {
        return try {
            val doc = nextMatchDoc.get().await()
            val currentMatch = doc.toObject(NextMatch::class.java) ?: return Result.failure(Exception("Utakmica nije pronađena"))
            
            val newList = currentMatch.attendingUsers.toMutableList()
            if (newList.contains(userId)) {
                newList.remove(userId)
            } else {
                newList.add(userId)
            }
            
            nextMatchDoc.update("attendingUsers", newList).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
