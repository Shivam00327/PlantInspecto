package com.example.plantinspection.Admin

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.plantinspection.DataModel.Plant

import com.example.plantinspection.Utility.AddEditPlantDialog
import com.example.plantinspection.Utility.PlantCard
import com.example.plantinspection.ViewModel.AuthState
import com.example.plantinspection.ViewModel.AuthViewModel
import com.example.plantinspection.ViewModel.PlantViewModel
import com.example.plantinspection.ViewModel.UserViewModel
import kotlinx.coroutines.launch

@Composable
fun AdminDashboardScreen(
    modifier: Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val adminViewModel: PlantViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()
    val plantViewModel: PlantViewModel = viewModel()
    val context = LocalContext.current
    val userList= userViewModel.userList.collectAsState().value
    val plantList by adminViewModel.plantList.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val authState = authViewModel.authState.observeAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editPlant by remember { mutableStateOf<Plant?>(null) }

    LaunchedEffect(true) {
        adminViewModel.fetchPlants()
    }
    LaunchedEffect(showDialog) {
        if (showDialog) userViewModel.fetchUsers()
    }



    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editPlant = null // null means we're adding, not editing
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Plant")
            }
        }

    ) { innerPadding ->

        LazyColumn(contentPadding = innerPadding) {
            items(plantList, key = { it.plantId }) { plant ->
                PlantCard(
                    plant = plant,
                    onClick = {
                        // Navigate to plant checkpoints screen
                        navController.navigate("plant_checkpoints/${plant.plantId}")
                    },
                    onEdit = {
                        editPlant = plant
                        showDialog = true
                    },
                    onDelete = {
                        coroutineScope.launch {
                            adminViewModel.deletePlant(plant.plantId)
                            snackbarHostState.showSnackbar("Deleted ${plant.name}")
                        }
                    }
                )
            }
        }

        if (showDialog) {
            AddEditPlantDialog(
                plant = editPlant,
                onDismiss = { showDialog = false },
                onSubmit = {
                    if (it.plantId.isBlank()) {
                        plantViewModel.addPlant(it)
                    } else {
                        plantViewModel.updatePlant(it)
                    }
                    showDialog = false
                },
                userList = userList
            )
        }
    }
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TextButton(onClick = {
            authViewModel.signout()
        }) {
            Text(text = "Sign out")
        }
    }
    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Unauthenticated -> navController.navigate("login")
            else -> Unit
        }
    }
}