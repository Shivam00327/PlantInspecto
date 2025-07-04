package com.example.plantinspection.Repository

import android.util.Log
import com.example.plantinspection.DataModel.CheckpointResponse
import com.example.plantinspection.DataModel.Plant
import com.example.plantinspection.DataModel.SimpleCheckpoint
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val usersRef = firestore.collection("users")
    private val plantsRef = firestore.collection("plants")
    private val checkpointsRef = firestore.collection("checkpoints")
    private val responseRef = firestore.collection("checkpoint_responses")




    suspend fun getAllUsers(): List<Pair<String, String>> {
        val snapshot = usersRef.get().await()

        val userList = snapshot.documents.mapNotNull { doc ->
            val email = doc.getString("email")
            val name = doc.getString("name")
            if (email != null && name != null) name to email else null
        }

        Log.d("FirestoreDebug", "User List: $userList")

        userList.forEach { user ->
            Log.d("FirestoreDebug", "Name: ${user.first}, Email: ${user.second}")
        }

        return userList
    }
    suspend fun getAssignedPlant(email:String):List<Plant>{
        val snapshot = plantsRef.whereEqualTo("assignedTo", email).get().await()
        val plantList = snapshot.documents.mapNotNull { doc ->
            val plant = doc.toObject(Plant::class.java)
            plant?.copy(plantId = doc.id) ?: Plant()
        }

        return plantList

    }
    suspend fun getCheckpointsForPlant(plantId: String): List<SimpleCheckpoint> {
        val snapshot = checkpointsRef.whereEqualTo("plantId", plantId).get().await()
        val checkpointList = snapshot.documents.mapNotNull { doc ->
            val checkpoint = doc.toObject(SimpleCheckpoint::class.java)
            checkpoint?.copy(checkpointId = doc.id) ?: SimpleCheckpoint()
        }
        return checkpointList
    }


    suspend fun submitResponses(responses: List<CheckpointResponse>, plantId: String) {
        val plantDocRef = responseRef.document(plantId).collection("checkpoints")

        val today = getCurrentDateString() // e.g., "2025-07-03"

        responses.forEach { response ->
            val documentId = "${response.checkpointId}_$today"
            val responseData = mapOf(
                "parameter" to response.parameter,
                "checkpointId" to response.checkpointId,
                "plantId" to plantId,
                "rating" to response.rating,
                "remarks" to response.remarks,
                "submittedAt" to System.currentTimeMillis(),

            )

            plantDocRef
                .document(documentId)
                .set(responseData) // This overwrites if already exists
                .await()
        }
    }

    fun getCurrentDateString(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return sdf.format(java.util.Date())
    }


}