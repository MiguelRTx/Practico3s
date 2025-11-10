package com.example.practico3.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.practico3.VM.TripOrganizerViewModel
@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun TripListScreen(
    viewModel: TripOrganizerViewModel,
    onTripClick: (Int) -> Unit,
    onMyTripsClick: () -> Unit,
    onAddTripClick: () -> Unit
) {
    val trips by viewModel.allTrips.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Todos los Viajes") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onMyTripsClick) {
                Text("Mis Viajes")
            }
        }
    ) { padding ->
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.fillMaxSize().padding(padding).wrapContentSize(androidx.compose.ui.Alignment.Center))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 8.dp)) {
                items(trips) { trip ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { trip.id?.let { onTripClick(it) } }) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = trip.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = "Usuario: ${trip.username}")
                            Text(text = "País: ${trip.country}")
                        }
                    }
                }
                item {
                    Button(onClick = onAddTripClick, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text("Crear Nuevo Viaje")
                    }
                }
            }
        }
    }
}