package dev.taiphuong.motif.core.ui.taste

import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.ui.Res
import dev.taiphuong.motif.core.ui.taste_style_brutalist
import dev.taiphuong.motif.core.ui.taste_style_editorial
import dev.taiphuong.motif.core.ui.taste_style_futuristic
import dev.taiphuong.motif.core.ui.taste_style_glassmorphism
import dev.taiphuong.motif.core.ui.taste_style_minimal
import dev.taiphuong.motif.core.ui.taste_style_playful
import dev.taiphuong.motif.core.ui.taste_style_retro
import dev.taiphuong.motif.core.ui.taste_theme_books
import dev.taiphuong.motif.core.ui.taste_theme_fashion
import dev.taiphuong.motif.core.ui.taste_theme_fitness
import dev.taiphuong.motif.core.ui.taste_theme_food
import dev.taiphuong.motif.core.ui.taste_theme_games
import dev.taiphuong.motif.core.ui.taste_theme_money
import dev.taiphuong.motif.core.ui.taste_theme_music
import dev.taiphuong.motif.core.ui.taste_theme_nature
import dev.taiphuong.motif.core.ui.taste_theme_planning
import dev.taiphuong.motif.core.ui.taste_theme_space
import dev.taiphuong.motif.core.ui.taste_theme_travel
import dev.taiphuong.motif.core.ui.taste_theme_weather
import dev.taiphuong.motif.core.ui.taste_tone_cool
import dev.taiphuong.motif.core.ui.taste_tone_earthy
import dev.taiphuong.motif.core.ui.taste_tone_midnight
import dev.taiphuong.motif.core.ui.taste_tone_mono
import dev.taiphuong.motif.core.ui.taste_tone_neon
import dev.taiphuong.motif.core.ui.taste_tone_pastel
import dev.taiphuong.motif.core.ui.taste_tone_warm
import dev.taiphuong.motif.domain.taste.model.TagKind
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

private val themeNames: Map<String, StringResource> = mapOf(
    "music" to Res.string.taste_theme_music,
    "travel" to Res.string.taste_theme_travel,
    "food" to Res.string.taste_theme_food,
    "fitness" to Res.string.taste_theme_fitness,
    "money" to Res.string.taste_theme_money,
    "weather" to Res.string.taste_theme_weather,
    "nature" to Res.string.taste_theme_nature,
    "games" to Res.string.taste_theme_games,
    "books" to Res.string.taste_theme_books,
    "space" to Res.string.taste_theme_space,
    "fashion" to Res.string.taste_theme_fashion,
    "planning" to Res.string.taste_theme_planning,
)

private val styleNames: Map<String, StringResource> = mapOf(
    "glassmorphism" to Res.string.taste_style_glassmorphism,
    "minimal" to Res.string.taste_style_minimal,
    "brutalist" to Res.string.taste_style_brutalist,
    "playful" to Res.string.taste_style_playful,
    "editorial" to Res.string.taste_style_editorial,
    "retro" to Res.string.taste_style_retro,
    "futuristic" to Res.string.taste_style_futuristic,
)

private val toneNames: Map<String, StringResource> = mapOf(
    "warm" to Res.string.taste_tone_warm,
    "cool" to Res.string.taste_tone_cool,
    "earthy" to Res.string.taste_tone_earthy,
    "pastel" to Res.string.taste_tone_pastel,
    "neon" to Res.string.taste_tone_neon,
    "mono" to Res.string.taste_tone_mono,
    "midnight" to Res.string.taste_tone_midnight,
)

internal val themeIcons: Map<String, DrawableResource> = mapOf(
    "music" to MotifIcons.MusicNote,
    "travel" to MotifIcons.Travel,
    "food" to MotifIcons.Restaurant,
    "fitness" to MotifIcons.FitnessCenter,
    "money" to MotifIcons.Savings,
    "weather" to MotifIcons.PartlyCloudyDay,
    "nature" to MotifIcons.Eco,
    "games" to MotifIcons.SportsEsports,
    "books" to MotifIcons.MenuBook,
    "space" to MotifIcons.RocketLaunch,
    "fashion" to MotifIcons.Checkroom,
    "planning" to MotifIcons.EventNote,
)

val TagKind.displayNames: Map<String, StringResource>
    get() = when (this) {
        TagKind.THEME -> themeNames
        TagKind.STYLE -> styleNames
        TagKind.TONE -> toneNames
    }
