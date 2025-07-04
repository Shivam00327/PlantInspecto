package com.example.plantinspection.Utility

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.plantinspection.DataModel.Plant

@Composable
@OptIn(ExperimentalMaterial3Api::class)

fun AddEditPlantDialog(
    plant: Plant?,
    onDismiss: () -> Unit,
    onSubmit: (Plant) -> Unit,
    userList: List<Pair<String, String>>
) {
    Log.d("AddEditPlantDialog", "User List: $userList")
    var name by remember { mutableStateOf(plant?.name ?: "") }
    var location by remember { mutableStateOf(plant?.location ?: "") }
    var description by remember { mutableStateOf(plant?.description ?: "") }

    var expanded by remember { mutableStateOf(false) }
    var selectedUser by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(plant?.assignedTo) {
        if (plant?.assignedTo != null) {
            selectedUser = userList.find { it.first == plant.assignedTo }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (plant == null) "Add Plant" else "Edit Plant") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") }
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") }
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Use ExposedDropdownMenuBox instead
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedUser?.second ?: "Select user",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assign to user") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        userList.forEach { user ->
                            DropdownMenuItem(
                                text = { Text(user.first) },
                                onClick = {
                                    selectedUser = user
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            Log.d("shi", selectedUser?.second.toString())
        },

        confirmButton = {
            Button(onClick = {
                val updated = Plant(
                    plantId = plant?.plantId ?: "",
                    name = name,
                    location = location,
                    description = description,

                    assignedTo = selectedUser?.second ?: ""

                )
                onSubmit(updated)
            }) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
