package dev.taiphuong.motif.data.widget.weather

import kotlin.time.Duration

internal actual fun weatherConnection(timeout: Duration): WeatherConnection = UrlSessionWeatherConnection(timeout)
