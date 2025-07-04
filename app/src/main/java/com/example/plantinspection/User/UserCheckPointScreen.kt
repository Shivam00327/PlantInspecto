package com.example.plantinspection.User

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantinspection.DataModel.CheckpointResponse
import com.example.plantinspection.ViewModel.AuthViewModel
import com.example.plantinspection.ViewModel.CheckpointViewModel
import com.example.plantinspection.ViewModel.UserViewModel

@Composable
fun UserCheckpointScreen(
    plantId: String,
    plantName: String,
    authViewModel: AuthViewModel

) {
    val viewModel: UserViewModel = viewModel()
    val checkpoints by viewModel.checkpointList.collectAsState()
    val context = LocalContext.current
    val responses = remember { mutableStateMapOf<String, String>() }
    val remarks = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(true) {
        viewModel.fetchCheckpointsPlantSpecific(plantId.toString())
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text("Inspecting: ${plantName}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(checkpoints) { checkpoint ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Parameter: ${checkpoint.parameter}", fontWeight = FontWeight.Bold)
                        Text("Request: ${checkpoint.request}")

                        val selectedOption = responses[checkpoint.checkpointId] ?: ""

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            listOf("Worse", "Good", "Best").forEach { option ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    RadioButton(
                                        selected = selectedOption == option,
                                        onClick = { responses[checkpoint.checkpointId] = option }
                                    )
                                    Text(option)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = remarks[checkpoint.checkpointId] ?: "",
                            onValueChange = { remarks[checkpoint.checkpointId] = it },
                            label = { Text("Remarks") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val currentTime = System.currentTimeMillis()
                val responseList = checkpoints.mapNotNull { checkpoint ->
                    val rating = responses[checkpoint.checkpointId]
                    val remark = remarks[checkpoint.checkpointId] ?: ""

                    rating?.let {
                        CheckpointResponse(
                            checkpointId = checkpoint.checkpointId,
                            plantId = plantId,
                            parameter = checkpoint.parameter, // ✅ Included here
                            rating = it,
                            remarks = remark,
                            submittedAt = currentTime
                        )
                    }
                }
                viewModel.submitResponses(plantId, responseList,
                    onSuccess = {
                        Toast.makeText(context, "Submitted successfully", Toast.LENGTH_SHORT).show()

                    },
                    onFailure = {
                        Toast.makeText(context, "Failed to submit: ", Toast.LENGTH_SHORT).show()
                    }
                )
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Submit Report")
        }
    }
}