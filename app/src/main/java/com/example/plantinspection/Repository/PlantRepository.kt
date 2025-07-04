package com.example.plantinspection.Repository

import com.example.plantinspection.DataModel.Plant
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class PlantRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val plantsRef = firestore.collection("plants")

    suspend fun addPlant(plant: Plant) {
        val id = plantsRef.document().id
        val newPlant = plant.copy(plantId = id)
        plantsRef.document(id).set(newPlant).await()
    }

    suspend fun getAllPlants(): List<Plant> {
        val snapshot = firestore.collection("plants").get().await()
        return snapshot.documents.map { doc ->
            val plant = doc.toObject(Plant::class.java)
            plant?.copy(plantId = doc.id) ?: Plant()
        }
    }

    suspend fun deletePlant(plantId: String) {
        plantsRef.document(plantId).delete().await()
    }

    suspend fun updatePlant(plant: Plant) {
        plantsRef.document(plant.plantId).set(plant).await()
    }
}