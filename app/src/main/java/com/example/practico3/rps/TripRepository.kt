package com.example.practico3.rps

import com.example.practico3.data.model.Place
import com.example.practico3.data.model.Trip
import com.example.practico3.data.network.TripApi

class TripRepository(private val api: TripApi) {
    suspend fun getAllTrips() = api.getAllTrips()
    suspend fun createTrip(trip: Trip) = api.createTrip(trip)
    suspend fun updateTrip(id: Int, trip: Trip) = api.updateTrip(id, trip)
    suspend fun deleteTrip(id: Int) = api.deleteTrip(id)
    suspend fun getTripsByUsername(username: String) = api.getTripsByUsername(username)

    suspend fun getPlacesByTripId(tripId: Int) = api.getPlacesByTripId(tripId)
    suspend fun createPlace(place: Place) = api.createPlace(place)
    suspend fun updatePlace(id: Int, place: Place) = api.updatePlace(id, place)
    suspend fun deletePlace(id: Int) = api.deletePlace(id)
}