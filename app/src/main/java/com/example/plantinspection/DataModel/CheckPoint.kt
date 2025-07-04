package com.example.plantinspection.DataModel

// Data classes you'll need for checkpoints
data class SimpleCheckpoint(
    val checkpointId: String = "",
    val plantId: String = "",
    val parameter: String = "",
    val request: String = "",
    val createdAt: Long = System.currentTimeMillis()
)