package com.example.practico3.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.practico3.SessionManager
import com.example.practico3.VM.TripOrganizerViewModel
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    viewModel: TripOrganizerViewModel,
    tripId: Int,
    onAddPlaceClick: (Int) -> Unit,
    onPlaceClick: (tripId: Int, placeId: Int) -> Unit
) {
    val places by viewModel.selectedTripPlaces.collectAsState()
    val tripDetail by viewModel.currentTrip.collectAsState()
    val currentUsername by SessionManager.currentUsername.collectAsState()
    val isOwner = tripDetail?.username == currentUsername

    LaunchedEffect(tripId) {
        viewModel.loadTripDetails(tripId)
        viewModel.loadTripPlaces(tripId)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(tripDetail?.name ?: "Detalle del Viaje") }) },
        floatingActionButton = {
            if (isOwner) {
                FloatingActionButton(onClick = { onAddPlaceClick(tripId) }) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir Lugar")
                }
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

            if (places.isNotEmpty()) {
                item { Text("Lugares a Visitar:", style = MaterialTheme.typography.headlineSmall) }
            } else {
                item { Text("Este viaje aún no tiene lugares.", style = MaterialTheme.typography.bodyLarge) }
            }

            items(places) { place ->
                var cardModifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                if (isOwner && place.id != null) {
                    cardModifier = cardModifier.clickable {
                        onPlaceClick(tripId, place.id)
                    }
                }

                Card(modifier = cardModifier) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val imageModifier = Modifier.size(80.dp)
                        place.imageUrl?.let { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = place.name,
                                modifier = imageModifier,
                                contentScale = ContentScale.Crop
                            )
                        } ?: Box(modifier = imageModifier.background(Color.LightGray))
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(place.name, style = MaterialTheme.typography.titleMedium)
                            Text(place.city, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (!isOwner && tripDetail != null) {
                item {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Solo el creador (${tripDetail?.username ?: "usuario ajeno"}) puede añadir lugares.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}