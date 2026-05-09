package com.example.flightsearch.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {

    @Query(
        """
        SELECT * FROM airport
        WHERE name LIKE '%' || :searchText || '%'
           OR iata_code LIKE '%' || :searchText || '%'
        ORDER BY passengers DESC
        """
    )
    fun getAirportSuggestions(searchText: String): Flow<List<Airport>>

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code = :iataCode
        LIMIT 1
        """
    )
    suspend fun getAirportByIataCode(iataCode: String): Airport

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code != :departureCode
        ORDER BY passengers DESC
        """
    )
    fun getDestinationAirports(departureCode: String): Flow<List<Airport>>
}