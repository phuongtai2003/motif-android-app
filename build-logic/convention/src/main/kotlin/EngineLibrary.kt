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
import org.gradle.api.tasks.TaskProvider

private const val RELEASES = "https://github.com/google-ai-edge/LiteRT-LM/releases/download"
private const val ARCHIVE_SHA256 = "1bc82b9f478bd4dff4435adf8c23ebf499aa1891c44240a79476b916c7fa5ec5"
private const val LIBRARY_SHA256 = "45650db5a5012db342c76a8ada99c609aac86e80258b22c4ca1a7fce222e5549"

fun Project.engineLibraryFolder(): File =
    rootDir.resolve("engine/ios/${engineLibraryVersion()}/CLiteRTLM.xcframework")

fun Project.registerFetchEngineLibrary(): TaskProvider<Task> {
    val library = engineLibraryFolder()
    val address = "$RELEASES/v${engineLibraryVersion()}/${library.name}.zip"
    return tasks.register("fetchEngineLibrary") {
        doLast {
            if (!library.exists()) fetchLibrary(address, library)
            checkLibrary(library)
        }
    }
}

private fun Project.engineLibraryVersion(): String? = lib("litertlm-android").get().version

private fun fetchLibrary(address: String, library: File) {
    val unfinished = library.resolveSibling("unfinished")
    unfinished.toPath().deleteRecursively()
    unfinished.mkdirs()
    try {
        val archive = unfinished.resolve("${library.name}.zip")
        val unpacked = unfinished.resolve("unpacked")
        download(address, archive, library)
        checkSha256(archive, ARCHIVE_SHA256)
        runCommand("unzip", "-q", archive.path, "-d", unpacked.path, failure = "$archive can't be unpacked.")
        unpacked.resolve(library.name).toPath().moveTo(library.toPath())
    } finally {
        unfinished.toPath().deleteRecursively()
    }
}

private fun download(address: String, archive: File, library: File) = runCommand(
    "curl",
    "--fail",
    "--location",
    "--silent",
    "--show-error",
    "--output",
    archive.path,
    address,
    failure = "The build for iOS needs the library of the model engine in $library, and it could not be fetched. " +
        "Run the build again with a network, or load $address by hand, check that its SHA-256 is $ARCHIVE_SHA256, " +
        "and unpack it into ${library.parent}.",
)

private fun checkLibrary(library: File) {
    val actual = sha256OfAllFiles(library)
    if (actual != LIBRARY_SHA256) {
        library.toPath().deleteRecursively()
        throw GradleException(
            "A file in $library was changed, removed or added, so the whole library was deleted. The next build " +
                "fetches it again. The SHA-256 of all its files is $actual, not $LIBRARY_SHA256.",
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
