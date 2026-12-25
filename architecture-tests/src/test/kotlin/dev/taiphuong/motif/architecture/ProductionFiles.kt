package dev.taiphuong.motif.architecture

import java.io.File

internal val projectRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
    .first { File(it, "gradlew").exists() }

private val foldersWithoutProductionCode =
    setOf("build", "docs", ".claude", ".git", ".gradle", ".idea", ".kotlin")

private val productionSourceFolder = Regex("""/src/(?!(test|androidTest)([A-Z]\w*)?/)""")

internal val productionFiles: List<File> = projectRoot.walkTopDown()
    .onEnter { it.name !in foldersWithoutProductionCode || "/src/" in "/${pathInProject(it)}" }
    .filter { it.isFile && isProductionSource(pathInProject(it)) }
    .toList()

internal val productionCodeFiles: List<File> = productionFiles.filter { it.extension in setOf("kt", "java") }

internal fun pathInProject(file: File): String = file.relativeTo(projectRoot).invariantSeparatorsPath

internal fun isProductionSource(pathInProject: String): Boolean =
    productionSourceFolder.containsMatchIn("/$pathInProject")
