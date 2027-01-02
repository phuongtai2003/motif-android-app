package dev.taiphuong.motif.feature.widget.impl.designoftheday

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.widget.model.DayDesign

private val previewDesigns = listOf(
    previewDesign(3, "Harbor Lift", ComponentType.SCREEN, "label: Lift B\nbig: 4 | Going up\nbutton: Open the doors"),
    previewDesign(2, "Ring Ring", ComponentType.BUTTON, "button: Call Grandma"),
    previewDesign(1, "Leaf Finder", ComponentType.CARD, "title: A maple leaf\nbutton: Keep it"),
)

private fun previewDesign(id: Long, title: String, type: ComponentType, lines: String) = DayDesign(
    id = DesignId(id),
    recipe = Recipe(
        template = ARRANGED_TEMPLATE,
        title = title,
        slots = emptyMap(),
        tokens = defaultTokens,
        tags = listOf("warm"),
        blocks = checkNotNull(readBlocks(lines, type)),
    ),
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun DesignOfTheDayPreview() {
    MotifTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            DesignOfTheDayContent(
                state = DesignOfTheDayUiState(designs = previewDesigns),
                snackbarHostState = remember { SnackbarHostState() },
                onIntent = {},
            )
        }
    }
}
