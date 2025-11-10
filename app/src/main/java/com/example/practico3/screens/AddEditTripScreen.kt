package com.example.practico3.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.practico3.VM.TripOrganizerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTripScreen(
    viewModel: TripOrganizerViewModel,
    tripId: Int? = null,
    onSaveSuccess: () -> Unit
) {
    val isNewTrip = tripId == null
    val tripToEdit by viewModel.currentTripToEdit.collectAsState()
    val isEditingMode = isNewTrip

    LaunchedEffect(tripId) {
        viewModel.setTripForEditing(tripId)
    }

    var name by remember(tripToEdit) { mutableStateOf(tripToEdit?.name ?: "") }
    var country by remember(tripToEdit) { mutableStateOf(tripToEdit?.country ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(if (isNewTrip) "Crear Viaje" else "Editar Viaje")
            })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre del Viaje*") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = country,
                onValueChange = { country = it },
                label = { Text("País*") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))


            Button(
                onClick = {
                    if (name.isNotBlank() && country.isNotBlank()) {
                        viewModel.saveTrip(
                            id = tripId,
                            name = name,
                            country = country,
                            description = null
                        )
                        onSaveSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isNewTrip) "Crear Viaje" else "Actualizar Viaje")
            }
        }
    }
}