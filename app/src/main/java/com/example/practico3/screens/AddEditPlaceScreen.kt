package com.example.practico3.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.practico3.SessionManager
import com.example.practico3.VM.TripOrganizerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPlaceScreen(
    viewModel: TripOrganizerViewModel,
    tripId: Int,
    placeId: Int? = null,
    onSaveSuccess: () -> Unit
) {
    val isNewPlace = placeId == null
    val placeToEdit by viewModel.currentPlaceToEdit.collectAsState()
    val currentTrip by viewModel.currentTrip.collectAsState()
    val currentUsername by SessionManager.currentUsername.collectAsState()

    val isOwner = currentTrip?.username == currentUsername
    var isEditingMode by remember { mutableStateOf(isNewPlace) }
    val isEditingEnabled = isEditingMode
    val isReadOnly = !isEditingMode && placeId != null

    var name by remember(placeToEdit) { mutableStateOf(placeToEdit?.name ?: "") }
    var city by remember(placeToEdit) { mutableStateOf(placeToEdit?.city ?: "") }
    var description by remember(placeToEdit) { mutableStateOf(placeToEdit?.description ?: "") }
    var imageUrl by remember(placeToEdit) { mutableStateOf(placeToEdit?.imageUrl ?: "") }
    var timeToSpend by remember(placeToEdit) { mutableStateOf(placeToEdit?.timeToSpend ?: "") }
    var price by remember(placeToEdit) { mutableStateOf(placeToEdit?.price ?: "") }
    var directions by remember(placeToEdit) { mutableStateOf(placeToEdit?.directions ?: "") }

    LaunchedEffect(tripId) {
        viewModel.loadTripDetails(tripId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            isNewPlace -> "Añadir Nuevo Lugar"
                            isEditingMode -> "Editar Lugar"
                            else -> "Detalle del Lugar"
                        }
                    )
                },
                actions = {
                    if (isReadOnly && isOwner) {
                        IconButton(onClick = { isEditingMode = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())
        ) {

            if (!imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = placeToEdit?.name ?: "Lugar",
                    modifier = Modifier.fillMaxWidth().height(200.dp).padding(bottom = 16.dp),
                    contentScale = ContentScale.Crop
                )
            } else if (isReadOnly) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp).background(MaterialTheme.colorScheme.surfaceVariant).padding(bottom = 16.dp),
                    contentAlignment = Alignment.Center
                ) { Text("Imagen no disponible", style = MaterialTheme.typography.bodyMedium) }
            }

            Spacer(Modifier.height(16.dp))

            if (isEditingMode) {

                Text("Información Básica:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre del Lugar*") }, enabled = isEditingEnabled, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Ciudad*") }, enabled = isEditingEnabled, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(24.dp))

                Text("Detalles Adicionales:", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))

                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción") }, enabled = isEditingEnabled, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("URL de la Imagen") }, enabled = isEditingEnabled, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(value = timeToSpend, onValueChange = { timeToSpend = it }, label = { Text("Tiempo recomendado (ej: '8 horas')") }, enabled = isEditingEnabled, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Precio (ej: '100$')") }, enabled = isEditingEnabled, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(value = directions, onValueChange = { directions = it }, label = { Text("Indicaciones de cómo llegar") }, enabled = isEditingEnabled, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(24.dp))


                Button(
                    onClick = {
                        if (name.isNotBlank() && city.isNotBlank()) {
                            viewModel.savePlace(
                                placeId = placeId, tripId = tripId, name = name, city = city,
                                description = description.ifBlank { null }, imageUrl = imageUrl.ifBlank { null },
                                timeToSpend = timeToSpend.ifBlank { null }, price = price.ifBlank { null },
                                directions = directions.ifBlank { null }
                            )
                            isEditingMode = false
                            onSaveSuccess()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isNewPlace) "Crear Lugar" else "Actualizar Lugar")
                }

            } else {

                Text("Información Básica", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 12.dp))
                Text("Nombre del Lugar:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 12.dp))
                Text("Ciudad:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(city, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 24.dp))
                Text("Detalles Adicionales", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 12.dp))
                DetailItem(label = "Descripción", content = description)
                DetailItem(label = "Tiempo Recomendado", content = timeToSpend)
                DetailItem(label = "Precio:", content = price)
                DetailItem(label = "Indicaciones de Cómo Llegar", content = directions)

                Spacer(Modifier.height(24.dp))

                if (isReadOnly) {
                    Text("Solo el dueño puede editar esta información.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}


@Composable
fun DetailItem(label: String, content: String?) {
    if (!content.isNullOrBlank()) {
        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(content.ifBlank { "No especificado" }, style = MaterialTheme.typography.bodyLarge)
        }
    }
}