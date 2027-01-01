package dev.taiphuong.motif.feature.create.impl

import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.taste.model.TagKind
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

internal enum class Wish(
    val label: StringResource,
    val anyValue: StringResource,
    val icon: DrawableResource,
    val sticker: StickerShape,
) {
    TYPE(Res.string.create_type, Res.string.create_any_type, MotifIcons.Dashboard, StickerShape.COOKIE),
    THEME(Res.string.create_theme, Res.string.create_any_theme, MotifIcons.Interests, StickerShape.CLOVER),
    STYLE(Res.string.create_style, Res.string.create_any_style, MotifIcons.Style, StickerShape.BURST),
    COLORS(Res.string.create_colors, Res.string.create_any_colors, MotifIcons.Palette, StickerShape.COOKIE),
}

internal sealed interface Choice {
    val wish: Wish

    data class Type(val type: ComponentType) : Choice {
        override val wish: Wish get() = Wish.TYPE
    }

    data class Widget(val kind: WidgetKind) : Choice {
        override val wish: Wish get() = Wish.TYPE
    }

    data class Theme(val name: String) : Choice {
        override val wish: Wish get() = Wish.THEME
    }

    data class Style(val name: String) : Choice {
        override val wish: Wish get() = Wish.STYLE
    }

    data class Tone(val name: String) : Choice {
        override val wish: Wish get() = Wish.COLORS
    }

    data class FromTastes(override val wish: Wish) : Choice
}

internal fun DesignWishes.with(choice: Choice): DesignWishes = when (choice) {
    is Choice.Type -> copy(component = choice.type, widget = null)
    is Choice.Widget -> copy(component = ComponentType.WIDGET, widget = choice.kind)
    is Choice.Theme -> copy(theme = choice.name)
    is Choice.Style -> copy(styles = styles.toggled(choice.name))
    is Choice.Tone -> copy(tone = choice.name)
    is Choice.FromTastes -> without(choice.wish)
}

internal fun DesignWishes.has(choice: Choice): Boolean = when (choice) {
    is Choice.Type -> component == choice.type
    is Choice.Widget -> widget == choice.kind
    is Choice.Theme -> theme == choice.name
    is Choice.Style -> choice.name in styles
    is Choice.Tone -> tone == choice.name
    is Choice.FromTastes -> this == without(choice.wish)
}

internal fun DesignWishes.canPick(choice: Choice): Boolean =
    choice !is Choice.Style || has(choice) || styles.size < TagKind.STYLE.mostPicks

private fun DesignWishes.without(wish: Wish): DesignWishes = when (wish) {
    Wish.TYPE -> copy(component = null, widget = null)
    Wish.THEME -> copy(theme = null)
    Wish.STYLE -> copy(styles = emptyList())
    Wish.COLORS -> copy(tone = null)
}

private fun List<String>.toggled(style: String): List<String> = when {
    style in this -> this - style
    size < TagKind.STYLE.mostPicks -> this + style
    else -> this
}
