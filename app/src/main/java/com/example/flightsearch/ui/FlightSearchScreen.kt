package com.example.flightsearch.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.flightsearch.data.Airport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchScreen(
    viewModel: FlightSearchViewModel,
    modifier: Modifier = Modifier
) {
    val searchText by viewModel.searchText.collectAsState()
    val selectedAirport by viewModel.selectedAirport.collectAsState()
    val airportSuggestions by viewModel.airportSuggestions.collectAsState()
    val availableFlights by viewModel.availableFlights.collectAsState()
    val favoriteFlights by viewModel.favoriteFlights.collectAsState()

    var localSearchText by remember { mutableStateOf(searchText) }

    LaunchedEffect(searchText) {
        if (searchText != localSearchText) {
            localSearchText = searchText
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flight Search") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = localSearchText,
                onValueChange = {
                    localSearchText = it
                    viewModel.updateSearchText(it)
                },
                label = { Text("Enter departure airport") },
                modifier = Modifier.fillMaxWidth()
            )

            if (selectedAirport != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Flights from ${selectedAirport!!.iataCode}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(onClick = {
                        viewModel.clearSelectedAirport()
                        localSearchText = ""
                        viewModel.updateSearchText("")
                    }) {
                        Text("Clear")
                    }
                }
            } else {
                Text(
                    text = if (localSearchText.isBlank()) "Favorite Routes" else "Suggestions",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                )
            }

            when {
                selectedAirport == null && localSearchText.isBlank() -> {
                    FavoriteRoutesList(
                        routes = favoriteFlights,
                        onToggleFavorite = { viewModel.toggleFavorite(it) }
                    )
                }

                selectedAirport == null -> {
                    AirportSuggestionsList(
                        airports = airportSuggestions,
                        onAirportClick = {
                            viewModel.selectAirport(it)
                            localSearchText = it.iataCode
                        }
                    )
                }

                else -> {
                    FlightRoutesList(
                        routes = availableFlights,
                        onToggleFavorite = { viewModel.toggleFavorite(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun AirportSuggestionsList(
    airports: List<Airport>,
    onAirportClick: (Airport) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        items(airports) { airport ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onAirportClick(airport) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = airport.iataCode,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = airport.name)
                }
            }
        }
    }
}

@Composable
fun FlightRoutesList(
    routes: List<FlightRoute>,
    onToggleFavorite: (FlightRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        items(routes) { route ->
            FlightRouteCard(
                route = route,
                onToggleFavorite = onToggleFavorite
            )
        }
    }
}

@Composable
fun FavoriteRoutesList(
    routes: List<FlightRoute>,
    onToggleFavorite: (FlightRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    if (routes.isEmpty()) {
        Text(
            text = "No favorite routes saved yet.",
            modifier = modifier.padding(top = 8.dp)
        )
    } else {
        LazyColumn(modifier = modifier.fillMaxWidth()) {
            items(routes) { route ->
                FlightRouteCard(
                    route = route,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

@Composable
fun FlightRouteCard(
    route: FlightRoute,
    onToggleFavorite: (FlightRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${route.departureCode} → ${route.destinationCode}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = route.departureName)
            Text(text = route.destinationName)
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Button(onClick = { onToggleFavorite(route) }) {
                Text(if (route.isFavorite) "Remove Favorite" else "Save Favorite")
            }
        }
    }
}