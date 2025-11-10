package com.example.practico3.VM

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practico3.SessionManager
import com.example.practico3.data.model.Trip
import com.example.practico3.data.model.Place
import com.example.practico3.rps.TripRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TripOrganizerViewModel(private val repository: TripRepository) : ViewModel() {
    private val _allTrips = MutableStateFlow<List<Trip>>(emptyList())
    val allTrips: StateFlow<List<Trip>> = _allTrips.asStateFlow()

    private val _myTrips = MutableStateFlow<List<Trip>>(emptyList())
    val myTrips: StateFlow<List<Trip>> = _myTrips.asStateFlow()

    private val _selectedTripPlaces = MutableStateFlow<List<Place>>(emptyList())
    val selectedTripPlaces: StateFlow<List<Place>> = _selectedTripPlaces.asStateFlow()

    private val _currentTrip = MutableStateFlow<Trip?>(null)
    val currentTrip: StateFlow<Trip?> = _currentTrip.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val currentTripToEdit = MutableStateFlow<Trip?>(null)
    val currentPlaceToEdit = MutableStateFlow<Place?>(null)

    init {
        loadAllTrips()
        SessionManager.currentUsername
            .filterNotNull()
            .onEach { loadMyTrips(it) }
            .launchIn(viewModelScope)
    }

    fun loadAllTrips() { viewModelScope.launch { _isLoading.value = true; try { _allTrips.value = repository.getAllTrips() } finally { _isLoading.value = false } } }
    fun loadMyTrips(username: String) { viewModelScope.launch { _isLoading.value = true; try { _myTrips.value = repository.getTripsByUsername(username) } finally { _isLoading.value = false } } }

    fun loadTripDetails(tripId: Int) {
        _currentTrip.value = allTrips.value.find { it.id == tripId }
    }

    fun loadTripPlaces(tripId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _selectedTripPlaces.value = repository.getPlacesByTripId(tripId)
            } finally { _isLoading.value = false }
        }
    }

    fun setTripForEditing(tripId: Int?) {
        currentTripToEdit.value = allTrips.value.find { it.id == tripId }
    }
    fun setPlaceForEditing(placeId: Int?) {
        currentPlaceToEdit.value = selectedTripPlaces.value.find { it.id == placeId }
    }


    fun saveTrip(id: Int?, name: String, country: String, description: String? = null) {
        viewModelScope.launch {
            val username = SessionManager.currentUsername.value ?: return@launch
            val tripToSave = Trip(id = id, name = name, username = username, country = country, description = description)
            if (id == null) { repository.createTrip(tripToSave) } else { repository.updateTrip(id, tripToSave) }
            loadAllTrips(); loadMyTrips(username)
        }
    }

    fun deleteTrip(tripId: Int) {
        viewModelScope.launch {
            repository.deleteTrip(tripId)
            loadAllTrips(); loadMyTrips(SessionManager.currentUsername.value ?: "")
        }
    }

    fun savePlace(
        placeId: Int?,
        tripId: Int,
        name: String,
        city: String,
        description: String? = null,
        imageUrl: String? = null,
        timeToSpend: String? = null,
        price: String? = null,
        directions: String? = null
    ) {
        viewModelScope.launch {
            val placeToSave = Place(
                id = placeId,
                tripId = tripId,
                name = name,
                city = city,
                description = description,
                imageUrl = imageUrl,
                timeToSpend = timeToSpend,
                price = price,
                directions = directions
            )

            if (placeId == null) {
                repository.createPlace(placeToSave)
            } else {
                repository.updatePlace(placeToSave.id!!, placeToSave)
            }
            loadTripPlaces(tripId)
        }
    }
}