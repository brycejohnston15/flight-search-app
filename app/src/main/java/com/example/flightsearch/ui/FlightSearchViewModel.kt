package com.example.flightsearch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.AirportDao
import com.example.flightsearch.data.Favorite
import com.example.flightsearch.data.FavoriteDao
import com.example.flightsearch.data.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FlightRoute(
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String,
    val isFavorite: Boolean
)

class FlightSearchViewModel(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _selectedAirport = MutableStateFlow<Airport?>(null)
    val selectedAirport: StateFlow<Airport?> = _selectedAirport

    val searchText: StateFlow<String> =
        userPreferencesRepository.searchText.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        )

    val airportSuggestions: StateFlow<List<Airport>> =
        searchText.flatMapLatest { text ->
            if (text.isBlank()) {
                flow { emit(emptyList()) }
            } else {
                airportDao.getAirportSuggestions(text)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val favoritesFlow =
        favoriteDao.getAllFavorites().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val favoriteFlights: StateFlow<List<FlightRoute>> =
        favoritesFlow.flatMapLatest { favorites ->
            flow {
                val routes = favorites.map { favorite ->
                    val departure = airportDao.getAirportByIataCode(favorite.departureCode)
                    val destination = airportDao.getAirportByIataCode(favorite.destinationCode)
                    FlightRoute(
                        departureCode = departure.iataCode,
                        departureName = departure.name,
                        destinationCode = destination.iataCode,
                        destinationName = destination.name,
                        isFavorite = true
                    )
                }
                emit(routes)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val availableFlights: StateFlow<List<FlightRoute>> =
        combine(selectedAirport, favoritesFlow) { airport, favorites ->
            airport to favorites
        }.flatMapLatest { (airport, favorites) ->
            if (airport == null) {
                flow { emit(emptyList()) }
            } else {
                airportDao.getDestinationAirports(airport.iataCode).map { destinations ->
                    destinations.map { destination ->
                        FlightRoute(
                            departureCode = airport.iataCode,
                            departureName = airport.name,
                            destinationCode = destination.iataCode,
                            destinationName = destination.name,
                            isFavorite = favorites.any {
                                it.departureCode == airport.iataCode &&
                                        it.destinationCode == destination.iataCode
                            }
                        )
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun updateSearchText(text: String) {
        viewModelScope.launch {
            userPreferencesRepository.saveSearchText(text)
            if (text.isBlank()) {
                _selectedAirport.value = null
            }
        }
    }

    fun selectAirport(airport: Airport) {
        _selectedAirport.value = airport
        viewModelScope.launch {
            userPreferencesRepository.saveSearchText(airport.iataCode)
        }
    }

    fun clearSelectedAirport() {
        _selectedAirport.value = null
    }

    fun toggleFavorite(route: FlightRoute) {
        viewModelScope.launch {
            if (route.isFavorite) {
                favoriteDao.deleteFavorite(
                    departureCode = route.departureCode,
                    destinationCode = route.destinationCode
                )
            } else {
                favoriteDao.insertFavorite(
                    Favorite(
                        departureCode = route.departureCode,
                        destinationCode = route.destinationCode
                    )
                )
            }
        }
    }

    companion object {
        fun provideFactory(
            airportDao: AirportDao,
            favoriteDao: FavoriteDao,
            userPreferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                FlightSearchViewModel(
                    airportDao = airportDao,
                    favoriteDao = favoriteDao,
                    userPreferencesRepository = userPreferencesRepository
                )
            }
        }
    }
}