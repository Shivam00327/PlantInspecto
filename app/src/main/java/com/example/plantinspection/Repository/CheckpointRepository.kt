package com.example.plantinspection.Repository

import android.util.Log
import com.example.plantinspection.DataModel.CheckpointResponse
import com.example.plantinspection.DataModel.DailyReport
import com.example.plantinspection.DataModel.Plant
import com.example.plantinspection.DataModel.SimpleCheckpoint
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface CheckpointRepository {
    suspend fun getCheckpointsForPlant(plantId: String): List<SimpleCheckpoint>
    suspend fun getCheckpointById(checkpointId: String): SimpleCheckpoint?
    suspend fun addCheckpoint(checkpoint: SimpleCheckpoint): Result<String>
    suspend fun updateCheckpoint(checkpoint: SimpleCheckpoint): Result<Unit>
    suspend fun deleteCheckpoint(checkpointId: String): Result<Unit>
    suspend fun getPlantById(plantId: String): Plant?

}

// Repository Implementation using Firebase Firestore
class CheckpointRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : CheckpointRepository {

    private val checkpointsCollection = firestore.collection("checkpoints")
    private val plantsCollection = firestore.collection("plants")
    private val checkpointResponsesCollection = firestore.collection("checkpoint_responses")

    override suspend fun getCheckpointsForPlant(plantId: String): List<SimpleCheckpoint> {
        return try {
            val snapshot = checkpointsCollection
                .whereEqualTo("plantId", plantId)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                doc.toObject<SimpleCheckpoint>()?.copy(checkpointId = doc.id)
            }

        } catch (e: Exception) {
            Log.e("CheckpointRepository", "Error fetching checkpoints for plant $plantId", e)
            emptyList()
        }
    }

    override suspend fun getCheckpointById(checkpointId: String): SimpleCheckpoint? {
        return try {
            val snapshot = checkpointsCollection
                .document(checkpointId)
                .get()
                .await()

            snapshot.toObject<SimpleCheckpoint>()?.copy(checkpointId = snapshot.id)
        } catch (e: Exception) {
            Log.e("CheckpointRepository", "Error fetching checkpoint $checkpointId", e)
            null
        }
    }

    override suspend fun addCheckpoint(checkpoint: SimpleCheckpoint): Result<String> {
        return try {
            val docRef = checkpointsCollection.add(checkpoint.copy(checkpointId = "")).await()
            val generatedId = docRef.id
            docRef.update("checkpointId", generatedId).await()

            Result.success(generatedId)
        } catch (e: Exception) {
            Log.e("CheckpointRepository", "Error adding checkpoint", e)
            Result.failure(e)
        }
    }

    override suspend fun updateCheckpoint(checkpoint: SimpleCheckpoint): Result<Unit> {
        return try {
            checkpointsCollection
                .document(checkpoint.checkpointId)
                .set(checkpoint)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("CheckpointRepository", "Error updating checkpoint ${checkpoint.checkpointId}", e)
            Result.failure(e)
        }
    }

    override suspend fun deleteCheckpoint(checkpointId: String): Result<Unit> {
        return try {
            checkpointsCollection
                .document(checkpointId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("CheckpointRepository", "Error deleting checkpoint $checkpointId", e)
            Result.failure(e)
        }
    }

    override suspend fun getPlantById(plantId: String): Plant? {
        return try {
            val snapshot = plantsCollection
                .document(plantId)
                .get()
                .await()

            snapshot.toObject<Plant>()?.copy(plantId = snapshot.id)
        } catch (e: Exception) {
            Log.e("CheckpointRepository", "Error fetching plant $plantId", e)
            null
        }
    }
    suspend fun fetchReportsByDate(plantId: String): List<DailyReport> {
        val reports = mutableListOf<CheckpointResponse>()

        try {
            Log.d("Repository", "Fetching reports for plantId: $plantId")

            // Access the specific plant document directly
            val checkpointsSnapshot = checkpointResponsesCollection
                .document(plantId)  // This is the key - plantId is the document ID
                .collection("checkpoints")
                .get()
                .await()

            Log.d("Repository", "Found ${checkpointsSnapshot.documents.size} checkpoints for plantId: $plantId")

            for (checkpointDoc in checkpointsSnapshot.documents) {
                Log.d("Repository", "Processing checkpoint: ${checkpointDoc.id}")
                Log.d("Repository", "Checkpoint data: ${checkpointDoc.data}")

                val data = checkpointDoc.toObject(CheckpointResponse::class.java)
                if (data != null) {
                    reports.add(data)
                    Log.d("Repository", "Added checkpoint: $data")
                } else {
                    Log.w("Repository", "Failed to convert checkpoint document to object")
                }
            }

            Log.d("Repository", "Total reports collected: ${reports.size}")

            // Group by date and create DailyReport objects
            val dailyReports = reports.groupBy {
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(Date(it.submittedAt))
                date
            }.map { (date, list) ->
                DailyReport(date = date, checkpoints = list)
            }.sortedByDescending { it.date }

            Log.d("Repository", "Returning ${dailyReports.size} daily reports")
            return dailyReports

        } catch (e: Exception) {
            Log.e("Repository", "Error fetching reports: ${e.message}", e)
            return emptyList()
        }
    }


}
