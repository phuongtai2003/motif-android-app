package dev.taiphuong.motif.architecture

import java.io.File

internal val projectRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
    .first { File(it, "gradlew").exists() }

private const val PROJECT_DOCS_FOLDER = "docs"

private val foldersWithoutProductionCode =
    setOf("build", ".claude", ".git", ".gradle", ".idea", ".kotlin")

private const val LINE_START_WITH_WHOLE_STRINGS = """(?m)^([^"\n]*"(\\.|[^"\\\n])*")*[^"\n]*"""

private val productionSourceFolder = Regex("""/src/(?!(test|androidTest)([A-Z]\w*)?/)""")

internal val productionFiles: List<File> = projectRoot.walkTopDown()
    .onEnter { mayHoldProductionCode(pathInProject(it)) }
    .filter { it.isFile && isProductionSource(pathInProject(it)) }
    .toList()

internal val productionCodeFiles: List<File> = productionFiles.filter { it.extension in setOf("kt", "java") }

internal fun pathInProject(file: File): String = file.relativeTo(projectRoot).invariantSeparatorsPath

internal fun mayHoldProductionCode(folderInProject: String): Boolean = when {
    "/src/" in "/$folderInProject" -> true
    folderInProject == PROJECT_DOCS_FOLDER -> false
    else -> folderInProject.substringAfterLast('/') !in foldersWithoutProductionCode
}

internal fun isProductionSource(pathInProject: String): Boolean =
    productionSourceFolder.containsMatchIn("/$pathInProject")

internal fun nameOutsideStrings(name: String): Regex =
    Regex("""$LINE_START_WITH_WHOLE_STRINGS\b${Regex.escape(name)}\b""")
