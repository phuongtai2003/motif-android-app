package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import kotlinx.datetime.LocalDate

private val previewRecipe = Recipe(
    template = ARRANGED_TEMPLATE,
    title = "Red Gate",
    slots = emptyMap(),
    tokens = defaultTokens + listOf("bg", "surface", "primary", "accent", "text").zip(
        listOf("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A").map(TokenValue::Color),
    ),
    tags = listOf("playful", "warm"),
    blocks = checkNotNull(readWidget("art: ⛩️\nlabel: days until Japan", WidgetKind.COUNTDOWN)).copy(
        looks = mapOf(BlockLook.BIG_VALUE_COLORED.kind to BlockLook.BIG_VALUE_COLORED),
    ),
)

private val previewState = AddWidgetUiState(
    recipe = previewRecipe,
    step = AddWidgetStep.COUNTDOWN,
    text = "days until Japan",
    day = LocalDate(2027, 6, 20),
    today = LocalDate(2027, 5, 14),
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun AddWidgetPreview() {
    MotifTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            AddWidgetContent(
                state = previewState,
                snackbarHostState = remember { SnackbarHostState() },
                onIntent = {},
            )
        }
    }
}
