package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.domain.design.widget.WeatherHour
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.WeatherTexts

val copenhagen = City("Copenhagen", "Capital Region", "Denmark", 55.68, 12.57, "Europe/Copenhagen")

val hottestWeather = WeatherTexts(
    temperature = "104°",
    highAndLow = "▲ 104°  ▼ -40°",
    sky = "☀️",
    source = "12:00 PM · Open-Meteo.com",
    hours = listOf(
        WeatherHour("12:00 PM", "🌤️", "104°"),
        WeatherHour("3:00 PM", "⛈️", "100°"),
        WeatherHour("6:00 PM", "🌨️", "-40°"),
        WeatherHour("12:00 AM", "🌙", "-8°"),
    ),
    sentence = "",
)
