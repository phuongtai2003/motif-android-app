@file:OptIn(ExperimentalPathApi::class)

import java.io.File
import java.security.MessageDigest
import java.util.HexFormat
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively
import kotlin.io.path.moveTo
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskProvider

private const val ENGINE_RELEASES = "https://github.com/google-ai-edge/LiteRT-LM/releases/download"
private const val ENGINE_ARCHIVE_SHA256 = "1bc82b9f478bd4dff4435adf8c23ebf499aa1891c44240a79476b916c7fa5ec5"
private const val ENGINE_LIBRARY_SHA256 = "45650db5a5012db342c76a8ada99c609aac86e80258b22c4ca1a7fce222e5549"

private const val CIPHER_RELEASES = "https://github.com/sqlcipher/SQLCipher.swift/releases/download"
private const val CIPHER_ARCHIVE_SHA256 = "6f9bb444b0044ef5d05dd4fdcc85c0b4d4b5ce4ed938d7b6684c6b23fd4d960a"
private const val CIPHER_LIBRARY_SHA256 = "475be81eb26868d936de01d282c0233896633ef89db4512a0506acc5ebbffa3d"

private val swiftModes = listOf(
    listOf("-swift-version", "5"),
    listOf("-swift-version", "6"),
    listOf("-swift-version", "6", "-default-isolation", "MainActor"),
)

fun Project.engineLibraryFolder(): File =
    rootDir.resolve("engine/ios/${versionOf("litertlm-android")}/CLiteRTLM.xcframework")

fun Project.cipherLibraryFolder(): File =
    rootDir.resolve("cipher/ios/${versionOf("sqlcipher-android")}/SQLCipher.xcframework")

fun Project.registerFetchEngineLibrary(): TaskProvider<Task> = registerFetchLibrary(
    taskName = "fetchEngineLibrary",
    address = "$ENGINE_RELEASES/v${versionOf("litertlm-android")}/CLiteRTLM.xcframework.zip",
    archiveSha256 = ENGINE_ARCHIVE_SHA256,
    library = engineLibraryFolder(),
    librarySha256 = ENGINE_LIBRARY_SHA256,
    entries = listOf("*"),
)

fun Project.registerFetchCipherLibrary(): TaskProvider<Task> = registerFetchLibrary(
    taskName = "fetchCipherLibrary",
    address = "$CIPHER_RELEASES/${versionOf("sqlcipher-android")}/SQLCipher.xcframework.zip",
    archiveSha256 = CIPHER_ARCHIVE_SHA256,
    library = cipherLibraryFolder(),
    librarySha256 = CIPHER_LIBRARY_SHA256,
    entries = listOf("SQLCipher.xcframework/ios-arm64/*", "SQLCipher.xcframework/ios-arm64_x86_64-simulator/*"),
)

fun Project.registerCompileSwift(taskName: String, folder: File): TaskProvider<Task> = tasks.register(taskName) {
    val compiledModes = layout.buildDirectory.file("$taskName.txt").get().asFile
    enabled = System.getProperty("os.name").startsWith("Mac")
    inputs.dir(folder).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.file(compiledModes)
    doLast {
        swiftModes.forEach { mode -> compileSwift(folder, mode) }
        compiledModes.writeText(swiftModes.joinToString())
    }
}

private fun compileSwift(folder: File, mode: List<String>) {
    val files = folder.listFiles { file -> file.extension == "swift" }.orEmpty().sorted().map { it.path }
    runCommand(
        "xcrun", "--sdk", "iphonesimulator", "swiftc", "-typecheck", "-parse-as-library", "-warnings-as-errors",
        "-target", "arm64-apple-ios17.0-simulator",
        *mode.toTypedArray(),
        *files.toTypedArray(),
        failure = "The Swift files in $folder don't compile with ${mode.joinToString(" ")}.",
    )
}

private fun Project.versionOf(alias: String): String? = lib(alias).get().version

private fun Project.registerFetchLibrary(
    taskName: String,
    address: String,
    archiveSha256: String,
    library: File,
    librarySha256: String,
    entries: List<String>,
): TaskProvider<Task> = tasks.register(taskName) {
    doLast {
        if (!library.exists()) fetchLibrary(address, archiveSha256, library, entries)
        checkLibrary(library, librarySha256)
    }
}

private fun fetchLibrary(address: String, archiveSha256: String, library: File, entries: List<String>) {
    val unfinished = library.resolveSibling("unfinished")
    unfinished.toPath().deleteRecursively()
    unfinished.mkdirs()
    try {
        val archive = unfinished.resolve("${library.name}.zip")
        val unpacked = unfinished.resolve("unpacked")
        download(address, archiveSha256, archive, library, entries)
        checkSha256(archive, archiveSha256)
        unpack(archive, entries, unpacked)
        unpacked.resolve(library.name).toPath().moveTo(library.toPath())
    } finally {
        unfinished.toPath().deleteRecursively()
    }
}

private fun download(
    address: String,
    archiveSha256: String,
    archive: File,
    library: File,
    entries: List<String>,
) = runCommand(
    "curl",
    "--fail",
    "--location",
    "--silent",
    "--show-error",
    "--output",
    archive.path,
    address,
    failure = "The build for iOS needs the library $library, and it could not be fetched. Run the build again with a " +
        "network, or load $address by hand, check that its SHA-256 is $archiveSha256, " +
        "and unpack ${entries.joinToString(" and ")} of it into ${library.parent}.",
)

private fun unpack(archive: File, entries: List<String>, folder: File) = runCommand(
    "unzip",
    "-q",
    archive.path,
    *entries.toTypedArray(),
    "-d",
    folder.path,
    failure = "$archive can't be unpacked.",
)

private fun checkLibrary(library: File, expected: String) {
    val actual = sha256OfAllFiles(library)
    if (actual != expected) {
        library.toPath().deleteRecursively()
        throw GradleException(
            "A file in $library was changed, removed or added, so the whole library was deleted. The next build " +
                "fetches it again. The SHA-256 of all its files is $actual, not $expected.",
        )
    }
}

private fun checkSha256(file: File, expected: String) {
    val actual = file.sha256()
    if (actual != expected) {
        throw GradleException("$file is not the pinned file, so it was deleted. Its SHA-256 is $actual, not $expected.")
    }
}

private fun sha256OfAllFiles(folder: File): String = folder.walkTopDown()
    .filter { it.isFile && it.name != ".DS_Store" }
    .map { "${it.sha256()}  ${it.relativeTo(folder).invariantSeparatorsPath}\n" }
    .sorted()
    .joinToString("")
    .toByteArray()
    .sha256()

private fun File.sha256(): String = readBytes().sha256()

private fun ByteArray.sha256(): String = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(this))

private fun runCommand(vararg command: String, failure: String) {
    val process = ProcessBuilder(*command).redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader().readText()
    if (process.waitFor() != 0) throw GradleException("$failure\n$output")
}
