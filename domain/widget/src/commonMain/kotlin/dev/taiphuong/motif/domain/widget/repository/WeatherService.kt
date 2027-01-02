package dev.taiphuong.motif.domain.widget.repository

import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast

sealed interface CitySearch {
    data class Found(val cities: List<City>) : CitySearch

    data object NoConnection : CitySearch
}

interface WeatherService {
    suspend fun findCities(name: String, language: String): CitySearch

    suspend fun forecastFor(city: City): Forecast?
}
