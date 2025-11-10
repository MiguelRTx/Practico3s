package com.example.practico3.data.network

import com.example.practico3.data.model.Trip
import com.example.practico3.data.model.Place
import retrofit2.http.*

interface TripApi {

    @GET("trips")
    suspend fun getAllTrips(): List<Trip>

    @POST("trips")
    suspend fun createTrip(@Body trip: Trip): Trip

    @PUT("trips/{id}")
    suspend fun updateTrip(@Path("id") id: Int, @Body trip: Trip): Trip

    @DELETE("trips/{id}")
    suspend fun deleteTrip(@Path("id") id: Int)

    @GET("trips/{username}")
    suspend fun getTripsByUsername(@Path("username") username: String): List<Trip>

    // Lugares
    @GET("trips/{tripId}/places")
    suspend fun getPlacesByTripId(@Path("tripId") tripId: Int): List<Place>

    @POST("places")
    suspend fun createPlace(@Body place: Place): Place

    @PUT("places/{id}")
    suspend fun updatePlace(@Path("id") id: Int, @Body place: Place): Place

    @DELETE("places/{id}")
    suspend fun deletePlace(@Path("id") id: Int)
}