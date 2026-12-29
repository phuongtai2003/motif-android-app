package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertTrue

internal val projectRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
    .first { File(it, "gradlew").exists() }

private val topFoldersWithoutProductionCode = setOf("docs", "engine", "cipher")

private val foldersWithoutProductionCode =
    setOf("build", ".claude", ".git", ".gradle", ".idea", ".kotlin", "xcuserdata")

private const val LINE_START_WITH_WHOLE_STRINGS = """(?m)^([^"\n]*"(\\.|[^"\\\n])*")*[^"\n]*"""

private val productionSourceFolder = Regex("""/src/(?!(test([A-Z]\w*)?|\w*Test)/)""")

private val projectFiles: List<File> = projectRoot.walkTopDown()
    .onEnter { mayHoldProductionCode(pathInProject(it)) }
    .filter { it.isFile }
    .toList()

internal val productionFiles: List<File> = projectFiles.filter { isProductionSource(pathInProject(it)) }

internal val productionCodeFiles: List<File> = productionFiles.filter { it.extension in setOf("kt", "java") }

internal val buildFiles: List<File> = projectFiles.filter { isBuildFile(pathInProject(it)) }

internal val swiftFiles: List<File> = projectFiles.filter { it.extension == "swift" }

internal val composeTexts: List<File> =
    projectFiles.filter { it.name == "strings.xml" && "/composeResources/" in pathInProject(it) }

internal val cinteropDefinitions: List<File> = projectFiles.filter { it.extension == "def" }

internal val xcodeProjects: List<File> = projectFiles.filter { it.name == "project.pbxproj" }

internal val xcodeSettings: List<File> =
    projectFiles.filter { it.extension in setOf("plist", "xcconfig", "entitlements") }

internal val sharedModulePictures: Set<String> =
    projectFiles.map(::pathInProject).filter { "/src/screenshots/" in it && it.endsWith(".png") }.toSet()

internal fun readAll(files: List<File>): Map<String, String> {
    assertTrue(
        files.isNotEmpty(),
        "This rule found no file to read under $projectRoot. When a folder was moved or renamed, change its place in " +
            "ProductionFiles.kt or in the rule.",
    )
    return files.associate { pathInProject(it) to it.readText() }
}

internal fun filesThatName(names: Regex, texts: Map<String, String>): List<String> =
    texts.filterValues { names.containsMatchIn(it) }.keys.toList()

internal fun filesThatDoMoreThanLink(framework: String, library: Regex, files: Map<String, String>): List<String> {
    val linkerFlag = Regex(""""-framework",\s*$framework,""")
    return filesThatName(library, files.mapValues { (_, text) -> text.replace(linkerFlag, "") })
}

internal fun pathInProject(file: File): String = file.relativeTo(projectRoot).invariantSeparatorsPath

internal fun mayHoldProductionCode(folderInProject: String): Boolean = when {
    "/src/" in "/$folderInProject" -> true
    folderInProject in topFoldersWithoutProductionCode -> false
    else -> folderInProject.substringAfterLast('/') !in foldersWithoutProductionCode
}

internal fun isProductionSource(pathInProject: String): Boolean =
    productionSourceFolder.containsMatchIn("/$pathInProject")

private fun isBuildFile(pathInProject: String): Boolean =
    pathInProject.endsWith(".gradle.kts") || pathInProject.startsWith("build-logic/")

internal fun nameOutsideStrings(name: String): Regex =
    Regex("""$LINE_START_WITH_WHOLE_STRINGS\b${Regex.escape(name)}\b""")
