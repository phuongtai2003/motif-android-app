plugins {
    id("motif.shared.library")
}

val generateAssetConstants = tasks.register("generateAssetConstants") {
    val assets = layout.projectDirectory.dir("assets")
    val generatedSources = layout.buildDirectory.dir("generated/assets/kotlin")
    inputs.dir(assets).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(generatedSources)
    doLast {
        fun textOf(file: File) = "\"\"\"${file.readText().replace("$", "\${'$'}")}\"\"\""
        fun textsByFile(
            folder: String,
        ) = assets.dir(folder).asFile.listFiles { file -> file.extension == "json" }.orEmpty()
            .sortedBy { it.name }
            .joinToString("", prefix = "mapOf(\n", postfix = ")") { "    \"${it.name}\" to ${textOf(it)},\n" }
        generatedSources.get().file("AssetJson.kt").asFile.writeText(
            "package dev.taiphuong.motif.data.design\n\n" +
                "internal const val TOKENS_JSON = ${textOf(assets.file("tokens.json").asFile)}\n\n" +
                "internal const val PRESETS_JSON = ${textOf(assets.file("presets.json").asFile)}\n\n" +
                "internal const val THEME_TEXTS_JSON = ${textOf(assets.file("theme-texts.json").asFile)}\n\n" +
                "internal val TEMPLATE_JSON_BY_FILE: Map<String, String> = ${textsByFile("templates")}\n\n" +
                "internal val READY_MADE_JSON_BY_FILE: Map<String, String> = ${textsByFile("ready-made")}\n",
        )
    }
}

kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(generateAssetConstants)
            dependencies {
                implementation(projects.core.database)
                implementation(projects.domain.design)
                implementation(projects.core.model)
                implementation(libs.androidx.paging.common)
                implementation(libs.androidx.sqlite)
                implementation(libs.koin.core)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
            }
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
            implementation(projects.domain.generation)
            implementation(projects.domain.taste)
            implementation(libs.androidx.paging.testing)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
        }
    }
}

tasks.withType<Test>().configureEach {
    inputs.files("../../docs/sample-prompts.md", "../../docs/theme-texts.md")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
