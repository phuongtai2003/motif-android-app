package dev.taiphuong.motif.data.generation.repository

import dev.taiphuong.motif.domain.generation.model.BenchmarkReport
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

internal data class DeviceInfo(val model: String, val android: String, val sdk: Int)

private val prettyJson = Json { prettyPrint = true }

internal fun benchmarkJson(report: BenchmarkReport, savedAt: String, device: DeviceInfo): String =
    prettyJson.encodeToString(JsonElement.serializer(), benchmarkJsonObject(report, savedAt, device))

internal fun benchmarkJsonObject(report: BenchmarkReport, savedAt: String, device: DeviceInfo): JsonObject =
    buildJsonObject {
        put("savedAt", savedAt)
        putJsonObject("device") {
            put("model", device.model)
            put("android", device.android)
            put("sdk", device.sdk)
        }
        putJsonObject("modelFile") {
            put("name", report.modelFile.info.fileName)
            put("bytes", report.modelFile.info.sizeBytes)
        }
        put("backend", report.backend.name)
        put("gpuError", report.gpuError)
        putJsonObject("settings") {
            put("maxOutputTokens", report.settings.maxOutputTokens)
            put("temperature", report.settings.temperature)
            put("topK", report.settings.topK)
            put("topP", report.settings.topP)
            put("multiTokenPrediction", report.settings.multiTokenPrediction)
            put("replyFormat", report.settings.replyFormat.name)
        }
        put("loadMillis", report.loadMillis)
        put("modelAlreadyLoaded", report.wasModelAlreadyLoaded)
        putJsonArray("rows") {
            report.rows.forEach { row ->
                addJsonObject {
                    put("number", row.number)
                    put("millis", row.millis)
                    put("valid", row.valid)
                    put("usedRetry", row.usedRetry)
                    put("repairs", row.repairs)
                    put("error", row.error)
                    put("reply", row.reply)
                    put("outputTokens", row.stats?.outputTokens)
                    put("tokensPerSecond", row.stats?.tokensPerSecond)
                    put("firstTokenMillis", row.stats?.firstTokenMillis)
                }
            }
        }
        putJsonObject("summary") {
            put("valid", report.summary.validCount)
            put("retried", report.summary.retryCount)
            put("slowestMillis", report.summary.slowestMillis)
            put("medianMillis", report.summary.medianMillis)
            put("passed", report.summary.passed)
        }
    }
