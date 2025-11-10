package com.example.practico3.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FractionalThreshold
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.practico3.SessionManager
import com.example.practico3.VM.TripOrganizerViewModel

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MyTripsScreen(
    viewModel: TripOrganizerViewModel,
    onTripClick: (Int) -> Unit,
    onEditTripClick: (Int) -> Unit
) {
    val myTrips by viewModel.myTrips.collectAsState()
    val username = SessionManager.currentUsername.collectAsState().value

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis Viajes (${username ?: "Invitado"})") }) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 8.dp)) {
            items(myTrips, key = { it.id ?: it.name }) { trip ->
                val dismissState = rememberDismissState(
                    confirmStateChange = {
                        if (it == DismissValue.DismissedToEnd) {
                            trip.id?.let { id -> viewModel.deleteTrip(id) }
                            true
                        } else false
                    }
                )

                SwipeToDismiss(
                    state = dismissState,
                    modifier = Modifier.padding(vertical = 5.dp),
                    directions = setOf(DismissDirection.StartToEnd),
                    dismissThresholds = { FractionalThreshold(0.25f) },
                    background = {
                        val color = Color.Red
                        Box(
                            Modifier.fillMaxSize().background(color).padding(horizontal = 20.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text("Eliminar", color = Color.Black, style = MaterialTheme.typography.titleMedium)
                        }
                    },
                    dismissContent = {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { trip.id?.let { onTripClick(it) } }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = trip.name, style = MaterialTheme.typography.titleMedium)
                                    Text(text = "País: ${trip.country}")
                                }
                                IconButton(onClick = { trip.id?.let { onEditTripClick(it) } }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}
