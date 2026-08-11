package com.uvijekzedni.app.data.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.uvijekzedni.app.data.model.FootballLocation
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class LocationRepository {
    private val db = Firebase.firestore

    fun getLocations(): Flow<List<FootballLocation>> = callbackFlow {
        val listener = db.collection("locations")
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val locations = snapshot?.documents?.mapNotNull {
                    it.toObject(FootballLocation::class.java)?.copy(id = it.id)
                } ?: emptyList()
                trySend(locations)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addLocation(location: FootballLocation): Result<Unit> {
        return try {
            db.collection("locations").add(location).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteLocation(locationId: String): Result<Unit> {
        return try {
            db.collection("locations").document(locationId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
