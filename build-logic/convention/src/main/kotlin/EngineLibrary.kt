import java.io.File
import java.security.MessageDigest
import java.util.HexFormat
import kotlin.io.path.moveTo
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.tasks.TaskProvider

private const val RELEASES = "https://github.com/google-ai-edge/LiteRT-LM/releases/download"
private const val ARCHIVE_SHA256 = "1bc82b9f478bd4dff4435adf8c23ebf499aa1891c44240a79476b916c7fa5ec5"
private val binarySha256BySlice = mapOf(
    "ios-arm64" to "5f8f57d763ce1ecbff5470a467739f498a00f16bdc305b3383bd646cd59282f0",
    "ios-arm64-simulator" to "c652a72b4e8e6f21ea35e4dc8d06570169d84329de03d500b67103ebe9608b15",
)

fun Project.engineLibraryFolder(): File =
    rootDir.resolve("engine/ios/${engineLibraryVersion()}/CLiteRTLM.xcframework")

fun Project.registerFetchEngineLibrary(): TaskProvider<Task> {
    val library = engineLibraryFolder()
    val address = "$RELEASES/v${engineLibraryVersion()}/${library.name}.zip"
    return tasks.register("fetchEngineLibrary") {
        doLast {
            if (!library.exists()) fetchLibrary(address, library)
            checkBinaries(library)
        }
    }
}

private fun Project.engineLibraryVersion(): String? = lib("litertlm-android").get().version

private fun fetchLibrary(address: String, library: File) {
    val unfinished = library.resolveSibling("unfinished")
    unfinished.deleteRecursively()
    unfinished.mkdirs()
    try {
        val archive = unfinished.resolve("${library.name}.zip")
        val unpacked = unfinished.resolve("unpacked")
        download(address, archive, library)
        checkSha256(archive, ARCHIVE_SHA256)
        runCommand("unzip", "-q", archive.path, "-d", unpacked.path, failure = "$archive can't be unpacked.")
        unpacked.resolve(library.name).toPath().moveTo(library.toPath())
    } finally {
        unfinished.deleteRecursively()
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

private fun checkBinaries(library: File) {
    try {
        binarySha256BySlice.forEach { (slice, sha256) ->
            val binary = library.resolve("$slice/CLiteRTLM.framework/CLiteRTLM")
            checkIsThere(binary)
            checkSha256(binary, sha256)
        }
    } catch (error: GradleException) {
        library.deleteRecursively()
        throw error
    }
}

private fun checkIsThere(binary: File) {
    if (!binary.isFile) {
        throw GradleException("$binary is missing, so the whole library was deleted. The next build fetches it again.")
    }
}

private fun checkSha256(file: File, expected: String) {
    val actual = file.sha256()
    if (actual != expected) {
        throw GradleException("$file is not the pinned file, so it was deleted. Its SHA-256 is $actual, not $expected.")
    }
}

private fun File.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    forEachBlock { block, size -> digest.update(block, 0, size) }
    return HexFormat.of().formatHex(digest.digest())
}

private fun runCommand(vararg command: String, failure: String) {
    val process = ProcessBuilder(*command).redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader().readText()
    if (process.waitFor() != 0) throw GradleException("$failure\n$output")
}
