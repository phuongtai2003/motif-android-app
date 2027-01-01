package dev.taiphuong.motif.feature.detail.impl.component.prompt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ChoiceButtons
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.render.code.compose.composeCodeOf
import dev.taiphuong.motif.core.render.code.swiftui.swiftUiCodeOf
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.prompt.VaguePrompt
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.component.panel.Panel
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelGap
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelHeading
import dev.taiphuong.motif.feature.detail.impl.detail_compose
import dev.taiphuong.motif.feature.detail.impl.detail_compose_code
import dev.taiphuong.motif.feature.detail.impl.detail_full
import dev.taiphuong.motif.feature.detail.impl.detail_prompt
import dev.taiphuong.motif.feature.detail.impl.detail_swift_ui
import dev.taiphuong.motif.feature.detail.impl.detail_swift_ui_code
import dev.taiphuong.motif.feature.detail.impl.detail_vague
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptView
import dev.taiphuong.motif.feature.detail.impl.prompt.promptViews
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PromptPanel(
    prompt: CompiledPrompt,
    recipe: Recipe,
    vague: VaguePrompt?,
    otherDesigns: List<Recipe>,
    view: PromptView,
    highlightedToken: String?,
    includeScreenSizes: Boolean,
    onPhraseClick: ((String) -> Unit)?,
    onIncludeScreenSizesChange: (Boolean) -> Unit,
    onViewChange: (PromptView) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shownVague = vague.takeIf { view == PromptView.VAGUE }
    val composeCode = if (view == PromptView.COMPOSE) remember(recipe) { composeCodeOf(recipe) } else null
    val swiftUiCode = if (view == PromptView.SWIFT_UI) remember(recipe) { swiftUiCodeOf(recipe) } else null
    val heading = stringResource(headingOf(view))
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PanelGap)) {
        Panel(
            heading = {
                PromptHeading(heading) {
                    when {
                        composeCode != null -> PlainCopyButton(composeCode.file, clipLabel = heading)
                        swiftUiCode != null -> PlainCopyButton(swiftUiCode, clipLabel = heading)
                        shownVague != null -> PlainCopyButton(shownVague.text, clipLabel = heading)
                        else -> CopyButton(prompt.text, includeScreenSizes, onIncludeScreenSizesChange)
                    }
                }
            },
        ) {
            ViewButtons(recipe.promptViews, view, onViewChange)
            when {
                composeCode != null -> CodePanel(composeCode.shown, importsToAdd = composeCode.imports.size)
                swiftUiCode != null -> CodePanel(swiftUiCode, importsToAdd = null)
                shownVague != null -> VaguePromptText(shownVague.text, otherDesigns)
                else -> PromptText(prompt, highlightedToken, onPhraseClick)
            }
        }
        if (shownVague != null) LeftOpenPanel(shownVague.leftOpen)
    }
}

private fun headingOf(view: PromptView): StringResource = when (view) {
    PromptView.FULL, PromptView.VAGUE -> Res.string.detail_prompt
    PromptView.COMPOSE -> Res.string.detail_compose_code
    PromptView.SWIFT_UI -> Res.string.detail_swift_ui_code
}

@Composable
private fun PromptHeading(text: String, copyButton: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        PanelHeading(
            text = text,
            sticker = StickerShape.COOKIE,
            stickerColor = MaterialTheme.colorScheme.primaryContainer,
        )
        copyButton()
    }
}

@Composable
private fun ViewButtons(views: List<PromptView>, view: PromptView, onViewChange: (PromptView) -> Unit) {
    ChoiceButtons(
        labels = views.map { stringResource(it.label) },
        selectedIndex = views.indexOf(view),
        onSelect = { onViewChange(views[it]) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    )
}

private val PromptView.label: StringResource
    get() = when (this) {
        PromptView.FULL -> Res.string.detail_full
        PromptView.VAGUE -> Res.string.detail_vague
        PromptView.COMPOSE -> Res.string.detail_compose
        PromptView.SWIFT_UI -> Res.string.detail_swift_ui
    }
