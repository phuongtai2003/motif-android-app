package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.domain.design.TemplateManifest
import java.io.File

private val assets = File("src/main/assets")

internal val tokensFile = assets.resolve("tokens.json")
internal val presetsFile = assets.resolve("presets.json")

internal fun templateFiles(): List<File> = assets.resolve("templates").listFiles().orEmpty().sorted()

internal fun readManifests(): List<TemplateManifest> = templateFiles().map { parseTemplateManifest(it.readText()) }
