package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class EngineBuildTest {
    private val versions = File(projectRoot, "gradle/libs.versions.toml").readText()
    private val buildScript = File(projectRoot, "litert-gpu/build.sh").readText()

    @Test
    fun `our GPU library was built for the engine of the app`() {
        assertTrue(
            isBuiltForEngine(versions, buildScript),
            "The engine and litert-gpu/build.sh name different versions. Build the library again, see litert-gpu/README.md",
        )
    }

    @Test
    fun `a new engine without a new build is found`() {
        val versionsWithNewEngine = versions.replace(Regex("""(?m)^litertlm = ".*"$"""), "litertlm = \"99.0.0\"")

        assertFalse(isBuiltForEngine(versionsWithNewEngine, buildScript))
    }

    @Test
    fun `a new build that the app does not use is found`() {
        val scriptOfNewBuild = buildScript.replace(Regex("(?m)^NEW_VERSION=.*$"), "NEW_VERSION=99.0.0-gentle")

        assertFalse(isBuiltForEngine(versions, scriptOfNewBuild))
    }

    private fun isBuiltForEngine(versions: String, buildScript: String): Boolean {
        val engine = Regex("""(?m)^litertlm = "(.+)"$""").find(versions)?.groupValues?.get(1)
        val library = Regex("""(?m)^litert-gpu = .*strictly = "(.+?)"""").find(versions)?.groupValues?.get(1)
        return engine != null && library != null &&
            "\nLITERT_LM_TAG=v$engine\n" in buildScript &&
            "\nNEW_VERSION=$library\n" in buildScript
    }
}
