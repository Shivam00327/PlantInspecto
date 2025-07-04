package com.example.plantinspection.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantinspection.DataModel.CheckpointResponse
import com.example.plantinspection.DataModel.DailyReport
import com.example.plantinspection.DataModel.Plant
import com.example.plantinspection.DataModel.SimpleCheckpoint
import com.example.plantinspection.Repository.CheckpointRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CheckpointViewModel : ViewModel() {
    val repository= CheckpointRepositoryImpl()
    private val _checkpointList = MutableStateFlow<List<SimpleCheckpoint>>(emptyList())
    val checkpointList: StateFlow<List<SimpleCheckpoint>> = _checkpointList.asStateFlow()

    private val _checkpointsResponse = MutableStateFlow<List<DailyReport>>(emptyList())
    val checkpointsResponse: StateFlow<List<DailyReport>> = _checkpointsResponse.asStateFlow()


    private val _currentPlant = MutableStateFlow<Plant?>(null)
    val currentPlant: StateFlow<Plant?> = _currentPlant.asStateFlow()

    fun fetchPlantDetails(plantId: String) {
        // Implement fetching plant details from your data source
        viewModelScope.launch {
            try {
                 val plant = repository.getPlantById(plantId)
                 _currentPlant.value = plant
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun fetchCheckpoints(plantId: String) {
        // Implement fetching checkpoints for the plant
        Log.d("CheckpointViewModel", "Fetching checkpoints for plantId: $plantId")
        viewModelScope.launch {
            try {
                 val checkpoints = repository.getCheckpointsForPlant(plantId)
                 _checkpointList.value = checkpoints
                Log.d("CheckpointViewModel", "Fetched checkpoints: $checkpoints")
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun addCheckpoint(checkpoint: SimpleCheckpoint) {
        viewModelScope.launch {
            try {
                repository.addCheckpoint(checkpoint)
                // Refresh the list
                fetchCheckpoints(checkpoint.plantId)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateCheckpoint(checkpoint: SimpleCheckpoint) {
        viewModelScope.launch {
            try {
                repository.updateCheckpoint(checkpoint)
                // Refresh the list
                fetchCheckpoints(checkpoint.plantId)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun deleteCheckpoint(checkpointId: String) {
        viewModelScope.launch {
            try {
                 repository.deleteCheckpoint(checkpointId)
                // Update the list by removing the deleted checkpoint
                _checkpointList.value = _checkpointList.value.filter {
                    it.checkpointId != checkpointId
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    fun getCheckpointById(plantId: String) {
        viewModelScope.launch {
            try {
                val reports = repository.fetchReportsByDate(plantId) // Should return List<DailyReport>
                _checkpointsResponse.value = reports
                Log.d("CheckpointViewModel", "Fetched reports: $reports")
            } catch (e: Exception) {
                Log.e("CheckpointViewModel", "Error fetching reports: ${e.message}")
            }
        }
    }


}