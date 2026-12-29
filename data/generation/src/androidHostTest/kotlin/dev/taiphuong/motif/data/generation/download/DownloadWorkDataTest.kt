package dev.taiphuong.motif.data.generation.download

import androidx.work.Data
import kotlin.test.assertEquals
import org.junit.Test

class DownloadWorkDataTest {
    @Test
    fun `the saved bytes of a transfer are the same after writing and reading`() {
        val progress = DownloadProgress.Transferring(savedBytes = 3_486_040_063)

        assertEquals(progress, progress.toData().toDownloadProgress())
    }

    @Test
    fun `the check is the same after writing and reading`() {
        assertEquals(DownloadProgress.Checking, DownloadProgress.Checking.toData().toDownloadProgress())
    }

    @Test
    fun `empty data is a transfer with 0 saved bytes`() {
        assertEquals(DownloadProgress.Transferring(savedBytes = 0), Data.EMPTY.toDownloadProgress())
    }
}
