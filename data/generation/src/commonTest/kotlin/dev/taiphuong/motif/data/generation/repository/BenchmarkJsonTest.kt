package dev.taiphuong.motif.data.generation.repository

import dev.taiphuong.motif.core.testing.fixture.smallModelFile
import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.model.BenchmarkReport
import dev.taiphuong.motif.domain.generation.model.BenchmarkRow
import dev.taiphuong.motif.domain.generation.model.summarize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class BenchmarkJsonTest {
    private val rows = listOf(
        BenchmarkRow(
            1,
            4_200,
            valid = true,
            usedRetry = false,
            repairs = 1,
            error = null,
            reply = "{}",
            stats = ReplyStats(outputTokens = 85, tokensPerSecond = 41.5, firstTokenMillis = 320),
        ),
        BenchmarkRow(
            2,
            9_800,
            valid = false,
            usedRetry = true,
            repairs = 0,
            error = "cut off",
            reply = "{",
            stats = null,
        ),
    )
    private val report = BenchmarkReport(
        modelFile = smallModelFile,
        backend = Backend.CPU,
        gpuError = "LiteRtLmJniException: no OpenCL",
        settings = EngineSettings(multiTokenPrediction = true, replyFormat = ReplyFormat.SHORT),
        loadMillis = 8_100,
        wasModelAlreadyLoaded = true,
        rows = rows,
        summary = summarize(rows),
    )
    private val device = DeviceInfo(model = "V2352A", android = "16", sdk = 36)

    private val json: JsonObject =
        Json.parseToJsonElement(benchmarkJson(report, "2026-12-22T09:41:07+07:00", device)).jsonObject

    private fun JsonObject.text(name: String) = getValue(name).jsonPrimitive.content

    private fun JsonObject.child(name: String) = getValue(name).jsonObject

    @Test
    fun `the file holds the date and the phone and the model file`() {
        assertEquals("2026-12-22T09:41:07+07:00", json.text("savedAt"))
        assertEquals("V2352A", json.child("device").text("model"))
        assertEquals("16", json.child("device").text("android"))
        assertEquals("36", json.child("device").text("sdk"))
        assertEquals("small.model", json.child("modelFile").text("name"))
        assertEquals("2480000000", json.child("modelFile").text("bytes"))
    }

    @Test
    fun `the file holds the backend and the settings with the reply format and the load time`() {
        assertEquals("CPU", json.text("backend"))
        assertEquals("LiteRtLmJniException: no OpenCL", json.text("gpuError"))
        val settings = json.child("settings")
        assertEquals("512", settings.text("maxOutputTokens"))
        assertEquals("1.0", settings.text("temperature"))
        assertEquals("64", settings.text("topK"))
        assertEquals("0.95", settings.text("topP"))
        assertEquals("true", settings.text("multiTokenPrediction"))
        assertEquals("SHORT", settings.text("replyFormat"))
        assertEquals("8100", json.text("loadMillis"))
    }

    @Test
    fun `the file says right after the load time that the model was already loaded`() {
        val keys = json.keys.toList()

        assertEquals("true", json.getValue("modelAlreadyLoaded").toString())
        assertEquals("modelAlreadyLoaded", keys[keys.indexOf("loadMillis") + 1])
    }

    @Test
    fun `every row is saved with its stats and missing stats are null`() {
        val saved = json.getValue("rows").jsonArray.map { it.jsonObject }

        assertEquals(2, saved.size)
        assertEquals("4200", saved[0].text("millis"))
        assertEquals("true", saved[0].text("valid"))
        assertEquals("1", saved[0].text("repairs"))
        assertEquals("85", saved[0].text("outputTokens"))
        assertEquals("41.5", saved[0].text("tokensPerSecond"))
        assertEquals("320", saved[0].text("firstTokenMillis"))
        assertEquals(JsonNull, saved[0].getValue("error"))
        assertEquals("cut off", saved[1].text("error"))
        assertEquals("true", saved[1].text("usedRetry"))
        assertEquals("{", saved[1].text("reply"))
        assertEquals(JsonNull, saved[1].getValue("outputTokens"))
        assertEquals(JsonNull, saved[1].getValue("tokensPerSecond"))
        assertEquals(JsonNull, saved[1].getValue("firstTokenMillis"))
    }

    @Test
    fun `the summary is saved`() {
        val summary = json.child("summary")

        assertEquals("1", summary.text("valid"))
        assertEquals("1", summary.text("retried"))
        assertEquals("9800", summary.text("slowestMillis"))
        assertEquals("7000", summary.text("medianMillis"))
        assertEquals("false", summary.text("passed"))
    }
}
