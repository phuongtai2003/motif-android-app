package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.newTestFolder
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

class LiteRtModelEngineTest {
    private val folder = newTestFolder()
    private val engine = LiteRtModelEngine(cacheFolder = { folder })

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a model file that does not exist gives a failed load and the engine goes on without a model`() = runTest {
        val missingFile = ModelFile(smallModel, path = (folder / smallModel.fileName).toString())

        val load = engine.load(missingFile, EngineSettings())
        val reply = engine.reply("What color is grass?", seed = 1)
        engine.close()

        assertEquals(FailureReason.UNKNOWN, assertIs<EngineLoadResult.Failed>(load).reason)
        assertEquals(EngineReply.Failed(FailureReason.UNKNOWN, "The model is not loaded."), reply)
    }
}
