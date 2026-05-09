package com.example.flightsearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.FlightSearchDatabase
import com.example.flightsearch.data.UserPreferencesRepository
import com.example.flightsearch.ui.FlightSearchScreen
import com.example.flightsearch.ui.FlightSearchViewModel
import com.example.flightsearch.ui.theme.FlightSearchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val database = FlightSearchDatabase.getDatabase(this)
        val userPreferencesRepository = UserPreferencesRepository(this)

        setContent {
            FlightSearchTheme {
                val flightSearchViewModel: FlightSearchViewModel = viewModel(
                    factory = FlightSearchViewModel.provideFactory(
                        airportDao = database.airportDao(),
                        favoriteDao = database.favoriteDao(),
                        userPreferencesRepository = userPreferencesRepository
                    )
                )
                FlightSearchScreen(viewModel = flightSearchViewModel)
            }
        }
    }
}