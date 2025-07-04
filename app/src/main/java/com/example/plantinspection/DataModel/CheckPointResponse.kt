package com.example.plantinspection.DataModel

data class CheckpointResponse(
    val checkpointId: String = "",
    val parameter: String = "",
    val plantId: String = "",
    val rating: String = "",     // Worse, Good, Best
    val remarks: String = "",
    val submittedAt: Long = System.currentTimeMillis()
)

