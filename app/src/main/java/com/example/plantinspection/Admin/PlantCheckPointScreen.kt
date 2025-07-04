package com.example.plantinspection.Admin

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.plantinspection.DataModel.SimpleCheckpoint

import com.example.plantinspection.Utility.EmptyCheckpointsState
import com.example.plantinspection.Utility.SimpleAddCheckpointDialog
import com.example.plantinspection.Utility.SimpleCheckpointCard
import com.example.plantinspection.ViewModel.CheckpointViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantCheckpointsScreen(
    plantId: String,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val checkpointViewModel: CheckpointViewModel = viewModel()
    val checkpointList by checkpointViewModel.checkpointList.collectAsState()
    Log.d("PlantCheckpointsScreen", "Checkpoint List: $checkpointList")
    val plant by checkpointViewModel.currentPlant.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var editCheckpoint by remember { mutableStateOf<SimpleCheckpoint?>(null) }

    LaunchedEffect(plantId) {
        checkpointViewModel.fetchPlantDetails(plantId)
        checkpointViewModel.fetchCheckpoints(plantId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = plant?.name ?: "Plant Checkpoints",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editCheckpoint = null
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Checkpoint")
            }
        }
    ) { innerPadding ->

        LazyColumn(
            contentPadding = innerPadding,
            modifier = modifier.fillMaxSize()
        ) {
            // Plant info header
            plant?.let { plantData ->
                item {
                    PlantInfoHeader(plant = plantData,navController=navController)
                }
            }

            // Checkpoints section
            item {
                Text(
                    text = "Assessment Checkpoints",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (checkpointList.isEmpty()) {
                item {
                    EmptyCheckpointsState(
                        onAddCheckpoint = { showAddDialog = true }
                    )
                }
            } else {
                items(checkpointList, key = { it.checkpointId }) { checkpoint ->
                    SimpleCheckpointCard(
                        checkpoint = checkpoint,
                        onEdit = {
                            editCheckpoint = checkpoint
                            showAddDialog = true
                        },
                        onDelete = {
                            coroutineScope.launch {
                                checkpointViewModel.deleteCheckpoint(checkpoint.checkpointId)
                                snackbarHostState.showSnackbar("Deleted checkpoint")
                            }
                        }
                    )
                }
            }

        }

        if (showAddDialog) {
            SimpleAddCheckpointDialog(
                checkpoint = editCheckpoint,
                plantId = plantId,
                onDismiss = { showAddDialog = false },
                onSubmit = { checkpoint ->
                    if (editCheckpoint == null) {
                        checkpointViewModel.addCheckpoint(checkpoint)
                    } else {
                        checkpointViewModel.updateCheckpoint(checkpoint)
                    }
                    showAddDialog = false
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            if (editCheckpoint == null) "Checkpoint added!" else "Checkpoint updated!"
                        )
                    }
                }
            )
        }
    }
}