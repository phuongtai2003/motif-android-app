package dev.taiphuong.motif.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** One color theme the user can pick. Light and dark themes are kept in separate lists. */
@Immutable
data class MotifColorTheme(
    val name: String,
    val background: Color,
    val surface: Color,
    val primary: Color,
    val onPrimary: Color,
    val text: Color,
    val mutedText: Color,
    val outline: Color,
)

object MotifColorThemes {
    val light: List<MotifColorTheme> = listOf(
        MotifColorTheme(
            name = "Paper",
            background = Color(0xFFF7F5F0),
            surface = Color(0xFFFFFFFF),
            primary = Color(0xFF2F4A6D),
            onPrimary = Color(0xFFFFFFFF),
            text = Color(0xFF1C1B19),
            mutedText = Color(0xFF5A5852),
            outline = Color(0xFFD6D2C8),
        ),
        MotifColorTheme(
            name = "Mist",
            background = Color(0xFFEEF2F5),
            surface = Color(0xFFFFFFFF),
            primary = Color(0xFF2D5F73),
            onPrimary = Color(0xFFFFFFFF),
            text = Color(0xFF17212B),
            mutedText = Color(0xFF4E5A66),
            outline = Color(0xFFCBD4DC),
        ),
        MotifColorTheme(
            name = "Sand",
            background = Color(0xFFF4EDE3),
            surface = Color(0xFFFFFBF5),
            primary = Color(0xFF7A4B2A),
            onPrimary = Color(0xFFFFFFFF),
            text = Color(0xFF2A2118),
            mutedText = Color(0xFF62564A),
            outline = Color(0xFFDCCFBF),
        ),
    )

    val dark: List<MotifColorTheme> = listOf(
        MotifColorTheme(
            name = "Ink",
            background = Color(0xFF121316),
            surface = Color(0xFF1E2026),
            primary = Color(0xFFA9C1FF),
            onPrimary = Color(0xFF10204A),
            text = Color(0xFFECEDEF),
            mutedText = Color(0xFFA6A9B0),
            outline = Color(0xFF3A3D45),
        ),
        MotifColorTheme(
            name = "Midnight",
            background = Color(0xFF0D1424),
            surface = Color(0xFF18213A),
            primary = Color(0xFF8FB8FF),
            onPrimary = Color(0xFF0A1A3A),
            text = Color(0xFFE6ECF7),
            mutedText = Color(0xFFA0ABC2),
            outline = Color(0xFF2E3A57),
        ),
        MotifColorTheme(
            name = "Forest",
            background = Color(0xFF0F1A15),
            surface = Color(0xFF1A2A22),
            primary = Color(0xFF8FD3A8),
            onPrimary = Color(0xFF0B2A18),
            text = Color(0xFFE5EFE8),
            mutedText = Color(0xFF9FB5A8),
            outline = Color(0xFF2F4438),
        ),
    )
}
