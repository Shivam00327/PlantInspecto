package com.example.plantinspection.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantinspection.DataModel.Plant
import com.example.plantinspection.Repository.PlantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PlantViewModel : ViewModel() {

    private val repository = PlantRepository()

    private val _plantList = MutableStateFlow<List<Plant>>(emptyList())
    val plantList: StateFlow<List<Plant>> = _plantList

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun fetchPlants() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _plantList.value = repository.getAllPlants()
            } catch (e: Exception) {
                _error.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun addPlant(plant: Plant) {
        viewModelScope.launch {
            try {
                repository.addPlant(plant)
                fetchPlants()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun deletePlant(plantId: String) {
        viewModelScope.launch {
            try {
                repository.deletePlant(plantId)
                fetchPlants()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updatePlant(updatedPlant: Plant) {
        viewModelScope.launch {
            try {
                repository.updatePlant(updatedPlant)
                fetchPlants()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
