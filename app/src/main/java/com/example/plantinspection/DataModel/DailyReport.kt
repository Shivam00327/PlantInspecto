package com.example.plantinspection.DataModel

data class DailyReport(
    val date: String, // e.g. "2025-07-03"
    val checkpoints: List<CheckpointResponse>
)