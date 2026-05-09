package com.example.flightsearch

import android.app.Application
import com.example.flightsearch.data.FlightSearchDatabase
import com.example.flightsearch.data.UserPreferencesRepository

class FlightSearchApplication : Application() {
    val database: FlightSearchDatabase by lazy {
        FlightSearchDatabase.getDatabase(this)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(this)
    }
}