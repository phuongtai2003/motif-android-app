package dev.taiphuong.motif.feature.practice.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.component.TitleBadge
import dev.taiphuong.motif.feature.practice.impl.Res
import dev.taiphuong.motif.feature.practice.impl.practice_empty
import dev.taiphuong.motif.feature.practice.impl.practice_empty_text
import dev.taiphuong.motif.feature.practice.impl.practice_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EmptyPractice(isLoading: Boolean, modifier: Modifier = Modifier) {
    Column(modifier) {
        TitleBadge(stringResource(Res.string.practice_title))
        if (!isLoading) NoDesigns(Modifier.weight(1f).fillMaxWidth())
    }
}

@Composable
private fun NoDesigns(modifier: Modifier) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconSticker(
            icon = MotifIcons.Interests,
            shape = StickerShape.BURST,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.size(96.dp),
        )
        Text(
            text = stringResource(Res.string.practice_empty),
            modifier = Modifier.padding(top = 16.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLargeEmphasized,
        )
        Text(
            text = stringResource(Res.string.practice_empty_text),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
