package com.example.practico3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.practico3.data.network.RetrofitClient
import com.example.practico3.rps.TripRepository
import com.example.practico3.VM.TripOrganizerViewModel
import com.example.practico3.VM.ViewModelFactory
import com.example.practico3.screens.*

class MainActivity : ComponentActivity() {

    private val viewModel: TripOrganizerViewModel by viewModels {
        val repository = TripRepository(RetrofitClient.instance)
        ViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            TripOrganizerNavHost(viewModel)
        }
    }
}

@Composable
fun TripOrganizerNavHost(viewModel: TripOrganizerViewModel) {
    val navController = rememberNavController()
    val currentUsername by SessionManager.currentUsername.collectAsState()
    val startRoute = "splash"

    NavHost(navController = navController, startDestination = startRoute) {

        composable("splash") {
            SplashScreen(
                onTimeout = {
                    if (currentUsername != null) {
                        navController.navigate("trip_list") { popUpTo("splash") { inclusive = true } }
                    } else {
                        navController.navigate("login") { popUpTo("splash") { inclusive = true } }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                onLogin = { username ->
                    SessionManager.login(username)
                    navController.navigate("trip_list") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("trip_list") {
            LaunchedEffect(Unit) {
                viewModel.loadAllTrips()
            }
            TripListScreen(
                viewModel = viewModel,
                onTripClick = { tripId -> navController.navigate("trip_detail/$tripId") },
                onMyTripsClick = { navController.navigate("my_trips") },
                onAddTripClick = { navController.navigate("add_edit_trip") }
            )
        }

        composable(
            "trip_detail/{tripId}",
            arguments = listOf(navArgument("tripId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getInt("tripId") ?: return@composable

            LaunchedEffect(tripId) {
                viewModel.loadTripPlaces(tripId)
                viewModel.loadTripDetails(tripId)
            }

            TripDetailScreen(
                viewModel = viewModel,
                tripId = tripId,
                onAddPlaceClick = {
                    navController.navigate("add_edit_place/$tripId")
                },
                onPlaceClick = { tripIdForPlace, placeId ->
                    navController.navigate("add_edit_place/$tripIdForPlace?placeId=$placeId")
                }
            )
        }


        composable("my_trips") {
            MyTripsScreen(
                viewModel = viewModel,
                onTripClick = { tripId -> navController.navigate("trip_detail/$tripId") },
                onEditTripClick = { tripId -> navController.navigate("add_edit_trip?tripId=$tripId") }
            )
        }
        composable(
            route = "add_edit_trip?tripId={tripId}",
            arguments = listOf(navArgument("tripId") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getInt("tripId")?.takeIf { it != -1 }
            LaunchedEffect(tripId) { viewModel.setTripForEditing(tripId) }

            AddEditTripScreen(
                viewModel = viewModel,
                tripId = tripId,
                onSaveSuccess = { navController.popBackStack() }
            )
        }
        composable(
            route = "add_edit_place/{tripId}?placeId={placeId}",
            arguments = listOf(
                navArgument("tripId") { type = NavType.IntType },
                navArgument("placeId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getInt("tripId") ?: return@composable
            val placeId = backStackEntry.arguments?.getInt("placeId")?.takeIf { it != -1 }

            LaunchedEffect(placeId) { viewModel.setPlaceForEditing(placeId) }

            AddEditPlaceScreen(
                viewModel = viewModel,
                tripId = tripId,
                placeId = placeId,
                onSaveSuccess = { navController.popBackStack() }
            )
        }
    }
}