package dev.taiphuong.motif.data.widget.weather

import kotlin.time.Duration

internal expect fun weatherConnection(timeout: Duration = WEATHER_TIMEOUT): WeatherConnection
