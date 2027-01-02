package dev.taiphuong.motif.data.widget.weather

import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.sampleClock
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.ForecastHour
import dev.taiphuong.motif.domain.widget.repository.CitySearch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TimeSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val LONGEST_ANSWER = 64 * 1024
private const val MUCH_TOO_LONG_ANSWER = 64 * 1024 * 1024
private const val ONE_HOUR_ANSWER =
    """{"hourly":{"time":[1798828200],"temperature_2m":[16.8],"weather_code":[0],"is_day":[1]}}"""
private val headersOfThePhone = setOf("Host", "Connection", "Accept", "Cache-Control", "Pragma")

class OpenMeteoWeatherServiceTest {
    private val kolkata = City("Kolkata", "West Bengal", "India", 22.56, 88.36, "Asia/Kolkata")

    @Test
    fun `the search sends the name and the language and nothing else`() = runTest {
        TestWeatherServer { sendAnswer(COPENHAGEN_ANSWER) }.use { server ->
            serviceOf(server).findCities("  Thành phố & #1+2 ", "vi-VN")

            val name = "Th%C3%A0nh%20ph%E1%BB%91%20%26%20%231%2B2"
            assertEquals("/v1/search?name=$name&count=20&language=vi", server.requests.single().path)
            assertHeadersNameOnlyMotif(server.requests.single())
        }
    }

    @Test
    fun `a language without two letters is sent as English`() = runTest {
        TestWeatherServer { sendAnswer(NO_CITY_ANSWER) }.use { server ->
            listOf("en", "", "fil-PH", "e&").forEach { serviceOf(server).findCities("Hue", it) }

            assertEquals(
                List(4) { "/v1/search?name=Hue&count=20&language=en" },
                server.requests.map { it.path },
            )
        }
    }

    @Test
    fun `the forecast sends the position with two decimals and nothing else`() = runTest {
        TestWeatherServer { sendAnswer(KOLKATA_FORECAST_ANSWER) }.use { server ->
            serviceOf(server).forecastFor(kolkata.copy(latitude = 22.56263, longitude = -0.00312))

            assertEquals(
                "/v1/forecast?latitude=22.56&longitude=0.0&hourly=temperature_2m,weather_code,is_day" +
                    "&timeformat=unixtime&timezone=auto&forecast_days=8",
                server.requests.single().path,
            )
            assertHeadersNameOnlyMotif(server.requests.single())
        }
    }

    @Test
    fun `no cookie comes back and no answer is kept`() = runTest {
        TestWeatherServer {
            sendAnswer(
                ONE_HOUR_ANSWER,
                headers = arrayOf("Set-Cookie: id=42; Max-Age=3600", "Cache-Control: max-age=3600"),
            )
        }.use { server ->
            val service = serviceOf(server)

            repeat(3) { assertNotNull(service.forecastFor(kolkata)) }

            assertEquals(3, server.requests.size)
            assertTrue(server.requests.none { "Cookie" in it.headers })
        }
    }

    @Test
    fun `anything but a readable answer 200 counts as no connection`() = runTest {
        val problems = mapOf<String, suspend TestConnection.(TestRequest) -> Unit>(
            "500" to { sendAnswer(COPENHAGEN_ANSWER, status = "500 Internal Server Error") },
            "400" to { sendAnswer(ERROR_ANSWER, status = "400 Bad Request") },
            "206" to { sendAnswer(COPENHAGEN_ANSWER, status = "206 Partial Content") },
            "204" to { sendHead("204 No Content") },
            "web page" to { sendAnswer("<html>Sign in to this Wi-Fi</html>") },
            "nothing" to { sendAnswer("") },
            "no HTTP" to { send("hello".encodeToByteArray()) },
            "cut" to {
                sendHead("200 OK", "Content-Length: ${COPENHAGEN_ANSWER.length + 100}")
                send(COPENHAGEN_ANSWER.encodeToByteArray())
            },
        )

        problems.forEach { (problem, answer) ->
            TestWeatherServer(answer).use { server ->
                assertNoConnection(problem, serviceOf(server))
            }
        }
    }

    @Test
    fun `a redirect is not followed`() = runTest {
        TestWeatherServer { request ->
            if (request.path == "/moved") {
                sendAnswer(COPENHAGEN_ANSWER)
            } else {
                sendAnswer("", status = "302 Found", headers = arrayOf("Location: /moved"))
            }
        }.use { server ->
            assertNoConnection("redirect", serviceOf(server))

            assertTrue(server.requests.none { it.path == "/moved" })
        }
    }

    @Test
    fun `no server counts as no connection`() = runTest {
        val closedServer = TestWeatherServer { }.also { it.close() }

        assertNoConnection("no server", serviceOf(closedServer))
    }

    @Test
    fun `an answer of 64 KB is read and one byte more is not`() = runTest {
        var spaces = LONGEST_ANSWER - ONE_HOUR_ANSWER.length
        TestWeatherServer { sendAnswer(ONE_HOUR_ANSWER + " ".repeat(spaces)) }.use { server ->
            assertNotNull(serviceOf(server).forecastFor(kolkata))
            spaces++
            assertNull(serviceOf(server).forecastFor(kolkata))
        }
    }

    @Test
    fun `reading ends while a much too long answer still comes in`() = runTest {
        val sentBytes = CompletableDeferred<Int>()
        TestWeatherServer {
            sendHead("200 OK")
            sentBytes.complete(sendUntilClosed(ByteArray(LONGEST_ANSWER) { ' '.code.toByte() }))
        }.use { server ->
            assertEquals(CitySearch.NoConnection, serviceOf(server).findCities("Copenhagen", "en"))

            assertTrue(inRealTime { sentBytes.await() } < MUCH_TOO_LONG_ANSWER)
        }
    }

    @Test
    fun `a server that is silent or sends one byte at a time ends after the time for the whole answer`() = runTest {
        val slowServers = listOf<suspend TestConnection.(TestRequest) -> Unit>(
            { receive() },
            {
                sendHead("200 OK")
                while (send(" ".encodeToByteArray())) delay(20.milliseconds)
            },
        )

        slowServers.forEach { answer ->
            TestWeatherServer(answer).use { server ->
                val start = TimeSource.Monotonic.markNow()

                assertNull(serviceOf(server, timeout = 400.milliseconds).forecastFor(kolkata))

                assertTrue(start.elapsedNow() in 400.milliseconds..3.seconds)
            }
        }
    }

    @Test
    fun `a cancelled call ends the connection`() = runTest {
        val connectionEnded = CompletableDeferred<Unit>()
        TestWeatherServer {
            while (receive() != null) continue
            connectionEnded.complete(Unit)
        }.use { server ->
            val call = launch(Dispatchers.Default) { serviceOf(server, timeout = 1000.seconds).forecastFor(kolkata) }
            inRealTime { while (server.requests.isEmpty()) delay(10.milliseconds) }

            call.cancel()

            inRealTime {
                call.join()
                connectionEnded.await()
            }
        }
    }

    @Test
    fun `only towns and cities are found in the order of Open-Meteo`() = runTest {
        val cities = citiesIn(COPENHAGEN_ANSWER)

        assertEquals(copenhagen, cities.first())
        assertEquals(
            listOf("Capital Region", "New York", "Free State", "Louisiana", "Ontario"),
            cities.map { it.region },
        )
        assertEquals(
            listOf("Missouri", "Illinois", "Massachusetts", "Ohio", "Tennessee"),
            citiesIn(SPRINGFIELD_ANSWER).map { it.region },
        )
        assertEquals(
            listOf(
                City(
                    name = "Thành phố Hồ Chí Minh",
                    region = "Thành phố Hồ Chí Minh",
                    country = "Việt Nam",
                    latitude = 10.82,
                    longitude = 106.63,
                    timeZone = "Asia/Ho_Chi_Minh",
                ),
            ),
            citiesIn(HO_CHI_MINH_CITY_ANSWER),
        )
        assertEquals(emptyList(), citiesIn(NO_CITY_ANSWER))
    }

    @Test
    fun `parts of a city and places that are gone or are no town are left out`() = runTest {
        val codes = listOf("PPLX", "PPLH", "PPLQ", "PPLW", "PPLCH", "AIRP", "ADM1", "", "PPLA3")

        val cities = citiesIn(codes.joinToString(prefix = """{"results":[""", postfix = "]}") { placeWith(code = it) })

        assertEquals(listOf("PPLA3"), cities.map { it.region })
    }

    @Test
    fun `a place that is broken is left out and the others stay`() = runTest {
        val broken = listOf(
            "null",
            "[]",
            "{}",
            placeWith(name = "null"),
            placeWith(name = "42"),
            placeWith(name = "\" \\n \""),
            placeWith(name = "\"\\u200b\\ufeff \\u202e\""),
            placeWith(latitude = "null"),
            placeWith(latitude = "\"55.1\""),
            placeWith(latitude = "90.01"),
            placeWith(latitude = "-1e999"),
            placeWith(latitude = "NaN"),
            placeWith(longitude = "180.5"),
        )

        val cities =
            citiesIn((broken + placeWith(name = "\"Whole\"")).joinToString(prefix = """{"results":[""", postfix = "]}"))

        assertEquals(listOf("Whole"), cities.map { it.name })
    }

    @Test
    fun `names become one short line and missing texts are empty`() = runTest {
        val longName = "a".repeat(5_000)
        val answer = """{"results":[
            {"name":" New\n\t\u0000York\u2028 City ","feature_code":"PPL","latitude":1,"longitude":2,"admin1":null},
            {"name":"$longName","feature_code":"PPL","latitude":1,"longitude":2,"country":"$longName"}
        ]}"""

        val (first, second) = citiesIn(answer)

        assertEquals(City("New York City", "", "", 1.0, 2.0, ""), first)
        assertEquals(100, second.name.length)
        assertEquals(100, second.country.length)
    }

    @Test
    fun `names lose the signs that turn the direction of text and the invisible spaces`() = runTest {
        val turningSigns = listOf("061c", "200e", "200f", "202a", "202b", "202c", "202d", "202e") +
            listOf("2066", "2067", "2068", "2069")
        val droppedSigns = (turningSigns + "200b" + "feff").joinToString("") { "\\u$it" }

        assertEquals("Hội An", shownNameOf("${droppedSigns}Hội$droppedSigns An$droppedSigns"))
    }

    @Test
    fun `names keep the joiners that some languages need`() = runTest {
        val persianAndSinhala = "\u06a9\u0631\u0645\u0627\u0646\u200c\u0634\u0627\u0647 \u0dc1\u0dca\u200d\u0dbb\u0dd3"

        assertEquals(persianAndSinhala, shownNameOf(persianAndSinhala))
    }

    @Test
    fun `a name cut at 100 characters never ends with half a sign`() = runTest {
        val rareSign = "\uD842\uDFB7"

        assertEquals("a".repeat(99), shownNameOf("a".repeat(99) + rareSign))
        assertEquals("a".repeat(98) + rareSign, shownNameOf("a".repeat(98) + rareSign))
    }

    @Test
    fun `an answer that is no list of cities counts as no connection`() = runTest {
        listOf("[]", "42", "{", """{"results":{}}""", """{"results":null}""", "[".repeat(LONGEST_ANSWER)).forEach {
            assertEquals(CitySearch.NoConnection, serviceWith(it).findCities("Copenhagen", "en"), it.take(40))
        }
    }

    @Test
    fun `the forecast holds each hour of eight days and the time it was loaded`() = runTest {
        val forecast = assertNotNull(serviceWith(KOLKATA_FORECAST_ANSWER).forecastFor(kolkata))

        assertEquals(sampleClock.now(), forecast.loadedAt)
        assertEquals(192, forecast.hours.size)
        assertEquals(
            ForecastHour(Instant.fromEpochSeconds(1_798_828_200), celsius = 16.8, code = 0, isDay = false),
            forecast.hours.first(),
        )
        assertTrue(forecast.hours[6].isDay)
        assertEquals(19.6, forecast.hours.last().celsius)
    }

    @Test
    fun `an hour without a usable value is left out`() = runTest {
        val answer = """{"hourly":{
            "time":           [7200, 0,    3600, null, "1", 1e30, -5, 10800, 14400, 18000, 21600, 25200],
            "temperature_2m": [2.0,  null, 1.5,  1,    1,   1,    1,  "3",   1e999, 99,    5,     -91],
            "weather_code":   [3,    3,    42,   3,    3,   3,    3,  3,     3,     3,     null,  3],
            "is_day":         [1,    1,    0,    1,    1,   1,    1,  1,     1,     1,     1,     1]
        }}"""

        val forecast = assertNotNull(serviceWith(answer).forecastFor(kolkata))

        assertEquals(
            listOf(
                ForecastHour(Instant.fromEpochSeconds(3600), celsius = 1.5, code = 42, isDay = false),
                ForecastHour(Instant.fromEpochSeconds(7200), celsius = 2.0, code = 3, isDay = true),
            ),
            forecast.hours,
        )
    }

    @Test
    fun `an answer without usable hours is no forecast`() = runTest {
        listOf(
            ERROR_ANSWER,
            "{}",
            """{"hourly":null}""",
            """{"hourly":{"time":[0],"temperature_2m":[1],"weather_code":[1]}}""",
            """{"hourly":{"time":[0,3600],"temperature_2m":[1],"weather_code":[1,1],"is_day":[1,1]}}""",
            """{"hourly":{"time":[],"temperature_2m":[],"weather_code":[],"is_day":[]}}""",
            """{"hourly":{"time":[0],"temperature_2m":[null],"weather_code":[1],"is_day":[1]}}""",
        ).forEach { assertNull(serviceWith(it).forecastFor(kolkata), it) }
    }

    @Test
    fun `a forecast of too many hours keeps the first ones`() = runTest {
        val hours = 2_000
        fun listOfAll(
            value: (Int) -> Any,
        ) = (0 until hours).joinToString(prefix = "[", postfix = "]") { "${value(it)}" }
        val answer = """{"hourly":{"time":${listOfAll { it * 3600 }},"temperature_2m":${listOfAll { 1 }},""" +
            """"weather_code":${listOfAll { 1 }},"is_day":${listOfAll { 1 }}}}"""

        val forecast: Forecast = assertNotNull(serviceWith(answer).forecastFor(kolkata))

        assertEquals(200, forecast.hours.size)
        assertEquals(Instant.fromEpochSeconds(0), forecast.hours.first().start)
    }

    private fun serviceOf(server: TestWeatherServer, timeout: Duration = WEATHER_TIMEOUT) = OpenMeteoWeatherService(
        connection = weatherConnection(timeout),
        now = sampleClock::now,
        searchAddress = "${server.address}/v1/search",
        forecastAddress = "${server.address}/v1/forecast",
    )

    private fun serviceWith(answer: String) = OpenMeteoWeatherService({ answer }, sampleClock::now)

    private suspend fun citiesIn(answer: String): List<City> =
        assertIs<CitySearch.Found>(serviceWith(answer).findCities("Copenhagen", "en")).cities

    private suspend fun shownNameOf(name: String): String =
        citiesIn("""{"results":[${placeWith(name = "\"$name\"")}]}""").single().name

    private fun placeWith(
        name: String = "\"Somewhere\"",
        latitude: String = "1",
        longitude: String = "2",
        code: String = "PPL",
    ) = """{"name":$name,"latitude":$latitude,"longitude":$longitude,"feature_code":"$code","admin1":"$code"}"""

    private suspend fun assertNoConnection(problem: String, service: OpenMeteoWeatherService) {
        assertEquals(CitySearch.NoConnection, service.findCities("Copenhagen", "en"), problem)
        assertNull(service.forecastFor(kolkata), problem)
    }

    private fun assertHeadersNameOnlyMotif(request: TestRequest) {
        val own = request.headers - headersOfThePhone
        assertEquals("Motif", own["User-Agent"])
        assertEquals("identity", own["Accept-Encoding"])
        assertTrue(own["Accept-Language"] in listOf(null, "en"))
        assertEquals(emptySet(), own.keys - setOf("User-Agent", "Accept-Encoding", "Accept-Language"))
    }

    private fun TestConnection.sendUntilClosed(block: ByteArray): Int {
        var sentBytes = 0
        while (sentBytes < MUCH_TOO_LONG_ANSWER && send(block)) sentBytes += block.size
        return sentBytes
    }

    private suspend fun <T> inRealTime(wait: suspend () -> T): T =
        withContext(Dispatchers.Default) { withTimeout(10.seconds) { wait() } }
}
