package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MotifProgressBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the progress bar reports its part of the range from 0 to 1`() {
        show { MotifProgressBar(fraction = 0.54f, isWaving = true) }

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.54f, 0f..1f))).assertExists()
    }

    @Test
    fun `the busy progress bar reports no fixed value`() {
        show { MotifBusyProgressBar() }

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertExists()
    }

    private fun show(progressBar: @Composable () -> Unit) = composeRule.setContent {
        MotifTheme(darkTheme = false) { progressBar() }
    }
}
