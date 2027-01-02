package dev.taiphuong.motif.core.testing.fake.widget

import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.repository.CitySearch
import dev.taiphuong.motif.domain.widget.repository.WeatherService

class FakeWeatherService(
    var onSearch: suspend (String) -> CitySearch = { CitySearch.Found(emptyList()) },
    var onForecast: suspend (City) -> Forecast? = { null },
) : WeatherService {
    val searches: MutableList<Pair<String, String>> = mutableListOf()
    val askedCities: MutableList<City> = mutableListOf()

    override suspend fun findCities(name: String, language: String): CitySearch {
        searches += name to language
        return onSearch(name)
    }

    override suspend fun forecastFor(city: City): Forecast? {
        askedCities += city
        return onForecast(city)
    }
}
