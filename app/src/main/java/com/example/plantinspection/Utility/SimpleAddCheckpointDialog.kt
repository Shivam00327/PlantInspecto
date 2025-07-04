package com.example.plantinspection.Utility

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.plantinspection.DataModel.SimpleCheckpoint
import java.util.UUID

@Composable
fun SimpleAddCheckpointDialog(
    checkpoint: SimpleCheckpoint?,
    plantId: String,
    onDismiss: () -> Unit,
    onSubmit: (SimpleCheckpoint) -> Unit
) {
    var parameter by remember { mutableStateOf(checkpoint?.parameter ?: "") }
    var request by remember { mutableStateOf(checkpoint?.request ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (checkpoint == null) "Add Checkpoint" else "Edit Checkpoint",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = parameter,
                    onValueChange = { parameter = it },
                    label = { Text("Parameter") },
                    placeholder = { Text("e.g., Height, pH Level, Water Amount") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = request,
                    onValueChange = { request = it },
                    label = { Text("Request") },
                    placeholder = { Text("e.g., Measure plant height in cm") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parameter.isNotBlank() && request.isNotBlank()) {
                        val newCheckpoint = SimpleCheckpoint(
                            checkpointId = checkpoint?.checkpointId ?: UUID.randomUUID().toString(),
                            plantId = plantId,
                            parameter = parameter.trim(),
                            request = request.trim(),
                            createdAt = checkpoint?.createdAt ?: System.currentTimeMillis()
                        )
                        onSubmit(newCheckpoint)
                    }
                },
                enabled = parameter.isNotBlank() && request.isNotBlank()
            ) {
                Text(if (checkpoint == null) "Add" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
