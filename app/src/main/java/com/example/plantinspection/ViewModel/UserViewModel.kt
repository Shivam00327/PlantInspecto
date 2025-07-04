package com.example.plantinspection.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.plantinspection.Repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantinspection.DataModel.CheckpointResponse
import com.example.plantinspection.DataModel.Plant
import com.example.plantinspection.DataModel.SimpleCheckpoint
import kotlinx.coroutines.launch

class UserViewModel: ViewModel() {
    private val repository = UserRepository()

    private val _userList = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val userList: StateFlow<List<Pair<String, String>>> = _userList


    private val _plantList= MutableStateFlow<List<Plant>>(emptyList())
    val plantList: StateFlow<List<Plant>> = _plantList

    private val _checkpointList= MutableStateFlow<List<SimpleCheckpoint>>(emptyList())
    val checkpointList: StateFlow<List<SimpleCheckpoint>> = _checkpointList


    fun fetchUsers() {
        viewModelScope.launch {
            try {
                _userList.value = repository.getAllUsers()
                Log.d("UserViewModel", "Users fetched: ${_userList.value}")
            } catch (e: Exception) {
                Log.e("UserViewModel", "Error fetching users: ${e.message}")
               // _error.value = "Failed to fetch users: ${e.message}"
            }
        }
    }
    fun fetchPlants(email:String) {
        viewModelScope.launch {
            try {
                _plantList.value = repository.getAssignedPlant(email)
                Log.d("UserViewModel", "Users fetched: ${_plantList.value}")
            }
            catch (e: Exception) {
                Log.e("UserViewModel", "Error fetching users: ${e.message}")
                // _error.value = "Failed to fetch users: ${e.message}"
            }
        }
    }

    fun fetchCheckpointsPlantSpecific(plantId: String) {
        viewModelScope.launch {
            try {
                val checkpoints = repository.getCheckpointsForPlant(plantId)
                _checkpointList.value = checkpoints
            } catch (e: Exception) {
                // Handle error
             }
        }
    }
    fun submitResponses(
        plantId: String,
        responses: List<CheckpointResponse>,   // Already includes parameter, rating, remarks
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // Pass full response list to the repository
                repository.submitResponses(responses, plantId)
                onSuccess()
            } catch (e: Exception) {
                onFailure(e)
            }
        }
    }






}