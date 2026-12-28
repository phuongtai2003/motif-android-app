package dev.taiphuong.motif.feature.library.impl.components

import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.domain.design.CollectionNameProblem
import dev.taiphuong.motif.domain.design.CollectionWriteResult
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class CollectionNameDialogScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun takenNameLight() = capture(darkTheme = false)

    @Test
    fun takenNameDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                CollectionNameDialog(
                    title = "New collection",
                    confirmLabel = "Create",
                    lastResult = CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN),
                    onConfirm = {},
                    onDismiss = {},
                    firstName = "Music app",
                )
            }
        }
        composeRule.onNode(isDialog()).captureRoboImage()
    }
}
