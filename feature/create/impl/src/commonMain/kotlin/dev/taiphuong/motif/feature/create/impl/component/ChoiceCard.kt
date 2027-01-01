package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.pick.PickButton
import dev.taiphuong.motif.core.designsystem.pick.PickCard
import dev.taiphuong.motif.core.ui.taste.PaletteBlocks
import dev.taiphuong.motif.core.ui.taste.displayNames
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.create.impl.Choice
import dev.taiphuong.motif.feature.create.impl.FoundWishes
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.Wish
import dev.taiphuong.motif.feature.create.impl.canPick
import dev.taiphuong.motif.feature.create.impl.create_from_tastes
import dev.taiphuong.motif.feature.create.impl.has
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val StickerSize = 40.dp

private val Wish.pictureHeight: Dp
    get() = when (this) {
        Wish.TYPE, Wish.THEME -> StickerSize
        Wish.STYLE -> 72.dp
        Wish.COLORS -> 56.dp
    }

private val Choice.displayName: StringResource
    get() = when (this) {
        is Choice.Type -> type.displayName
        is Choice.Widget -> kind.shortName
        is Choice.Theme -> TagKind.THEME.displayNames.getValue(name)
        is Choice.Style -> TagKind.STYLE.displayNames.getValue(name)
        is Choice.Tone -> TagKind.TONE.displayNames.getValue(name)
        is Choice.FromTastes -> Res.string.create_from_tastes
    }

@Composable
internal fun ChoiceCard(choice: Choice, found: FoundWishes, onPick: () -> Unit) {
    val name = stringResource(choice.displayName)
    val isPicked = found.wishes.has(choice)
    val color = MaterialTheme.colorScheme.surfaceContainerLowest
    if (choice.wish == Wish.STYLE) {
        PickCard(
            name = name,
            isPicked = isPicked,
            onPickedChange = { onPick() },
            enabled = found.wishes.canPick(choice),
            color = color,
        ) { ChoicePicture(choice, found) }
    } else {
        val description = (choice as? Choice.Widget)?.let { stringResource(it.kind.displayName) }
        PickButton(name, isPicked, onPick, color = color, role = Role.RadioButton, description = description) {
            ChoicePicture(choice, found)
        }
    }
}

@Composable
private fun ChoicePicture(choice: Choice, found: FoundWishes) {
    Box(Modifier.height(choice.wish.pictureHeight), contentAlignment = Alignment.Center) {
        when (choice) {
            is Choice.Type -> TypePicture(choice.type, canMakeType = true, StickerSize)

            is Choice.Widget -> TypeSticker(choice.kind.icon, canMakeType = true, StickerSize)

            is Choice.Theme -> ThemePicture(choice.name, StickerSize)

            is Choice.Style -> StylePicture(found.choices.styleSamples[choice.name], choice.wish.pictureHeight)

            is Choice.Tone -> PaletteBlocks(found.choices.tones.first { it.name == choice.name }.palettes)

            is Choice.FromTastes -> IconSticker(
                icon = MotifIcons.Bookmark,
                shape = StickerShape.COOKIE,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(StickerSize),
            )
        }
    }
}
