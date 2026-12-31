package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.model.ModelFile
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import okio.FileSystem

private const val MOST_TOKENS = 512

class LiteRtModelEngineTest {
    private val folder = newTestFolder()
    private val files = ModelFiles(cacheFolder = { folder }, filesFolder = { folder })
    private val engine = engineWith(freeBytes = Long.MAX_VALUE)

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    private fun engineWith(freeBytes: Long) =
        LiteRtModelEngine(cacheFolder = { folder }, space = EngineSpace(files) { freeBytes })

    @Test
    fun `a model file that does not exist gives a failed load and the engine goes on without a model`() = runTest {
        val missingFile = ModelFile(smallModel, path = (folder / smallModel.fileName).toString())

        val load = engine.load(missingFile, EngineSettings())
        val reply = engine.reply("What color is grass?", seed = 1, MOST_TOKENS)
        engine.close()

        assertEquals(FailureReason.UNKNOWN, assertIs<EngineLoadResult.Failed>(load).reason)
        assertEquals(EngineReply.Failed(FailureReason.UNKNOWN, "The model is not loaded."), reply)
    }

    @Test
    fun `a load without room for the cache fails before the engine is called`() = runTest {
        val fullPhone = engineWith(freeBytes = 0)
        val missingFile = ModelFile(smallModel, path = (folder / smallModel.fileName).toString())

        val load = fullPhone.load(missingFile, EngineSettings())
        val reply = fullPhone.reply("What color is grass?", seed = 1, MOST_TOKENS)

        assertEquals(FailureReason.NO_SPACE, assertIs<EngineLoadResult.Failed>(load).reason)
        assertEquals(EngineReply.Failed(FailureReason.UNKNOWN, "The model is not loaded."), reply)
    }
}
