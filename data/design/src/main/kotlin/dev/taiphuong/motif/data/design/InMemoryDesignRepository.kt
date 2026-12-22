package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TokenValue
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class InMemoryDesignRepository @Inject constructor() : DesignRepository {
    private val designs = sampleRecipes.mapIndexed { index, recipe -> Design(DesignId(index + 1L), recipe) }

    override fun observeDesigns(): Flow<List<Design>> = flowOf(designs)

    override fun observeDesign(id: DesignId): Flow<Design?> = flowOf(designs.find { it.id == id })
}

private val sampleRecipes = listOf(
    Recipe(
        template = "music_card_03",
        title = "Tidal Glass",
        slots = mapOf("title" to "Slow Harbor", "subtitle" to "Evening Mix"),
        tokens = mapOf(
            "bg" to TokenValue.Color("#0E2A33"),
            "primary" to TokenValue.Color("#2FA8A0"),
            "accent" to TokenValue.Color("#F2C38B"),
            "radius" to TokenValue.Number(32),
            "blur" to TokenValue.Number(24),
        ),
        tags = listOf("glassmorphism", "calm", "ocean"),
    ),
    Recipe(
        template = "music_card_03",
        title = "Slow Harbor",
        slots = mapOf("title" to "Last Ferry", "subtitle" to "North Pier Radio"),
        tokens = mapOf(
            "bg" to TokenValue.Color("#16213A"),
            "primary" to TokenValue.Color("#7FA8D9"),
            "accent" to TokenValue.Color("#C0E0DE"),
            "radius" to TokenValue.Number(20),
            "blur" to TokenValue.Number(16),
            "pressEase" to TokenValue.Option("smooth"),
            "pressDuration" to TokenValue.Number(260),
        ),
        tags = listOf("glassmorphism", "calm", "harbor"),
    ),
    Recipe(
        template = "music_card_03",
        title = "Paper Lantern",
        slots = mapOf("title" to "Festival Lights", "subtitle" to "Night Market Tapes"),
        tokens = mapOf(
            "bg" to TokenValue.Color("#3A1F1A"),
            "primary" to TokenValue.Color("#E0703C"),
            "accent" to TokenValue.Color("#FFC857"),
            "radius" to TokenValue.Number(12),
            "blur" to TokenValue.Number(0),
            "font" to TokenValue.Option("serif"),
        ),
        tags = listOf("minimal", "warm"),
    ),
    Recipe(
        template = "music_card_03",
        title = "Velvet Signal",
        slots = mapOf("title" to "After Midnight", "subtitle" to "Velvet Room Sessions"),
        tokens = mapOf(
            "bg" to TokenValue.Color("#2A0F2E"),
            "surface" to TokenValue.Color("#F7D6FF"),
            "surfaceAlpha" to TokenValue.Number(18),
            "primary" to TokenValue.Color("#C2409A"),
            "accent" to TokenValue.Color("#7A5CFF"),
            "text" to TokenValue.Color("#FFF5FF"),
            "radius" to TokenValue.Number(40),
            "blur" to TokenValue.Number(32),
            "space" to TokenValue.Number(24),
        ),
        tags = listOf("futuristic", "night"),
    ),
    Recipe(
        template = "sampler_01",
        title = "Quiet Orchard",
        slots = mapOf(
            "title" to "Under the Pear Tree",
            "body" to "Pick what is ripe, leave the rest, and come back on Sunday.",
            "action" to "Save my spot",
        ),
        tokens = mapOf(
            "bg" to TokenValue.Color("#E9F0E1"),
            "surface" to TokenValue.Color("#FFFDF7"),
            "surfaceAlpha" to TokenValue.Number(60),
            "primary" to TokenValue.Color("#4C7A4F"),
            "accent" to TokenValue.Color("#E8A87C"),
            "text" to TokenValue.Color("#1F2B1F"),
            "radius" to TokenValue.Number(24),
            "blur" to TokenValue.Number(12),
            "font" to TokenValue.Option("serif"),
        ),
        tags = listOf("editorial", "earthy", "light"),
    ),
    Recipe(
        template = "sampler_01",
        title = "Amber Static",
        slots = mapOf(
            "title" to "Signal Lost",
            "body" to "Channel 88 is off the air. The tape keeps running until dawn.",
            "action" to "Tune in",
        ),
        tokens = mapOf(
            "bg" to TokenValue.Color("#1A1410"),
            "surface" to TokenValue.Color("#2A211A"),
            "surfaceAlpha" to TokenValue.Number(70),
            "primary" to TokenValue.Color("#FFB000"),
            "accent" to TokenValue.Color("#FF5E3A"),
            "text" to TokenValue.Color("#FFE9C7"),
            "radius" to TokenValue.Number(4),
            "blur" to TokenValue.Number(8),
            "space" to TokenValue.Number(16),
            "borderWidth" to TokenValue.Number(2),
            "font" to TokenValue.Option("mono"),
            "pressEase" to TokenValue.Option("linear"),
            "pressDuration" to TokenValue.Number(120),
        ),
        tags = listOf("retro", "warm"),
    ),
    Recipe(
        template = "sampler_01",
        title = "Concrete Hour",
        slots = mapOf(
            "title" to "Level Four",
            "body" to "Raw walls, one bench, no signs. The lift opens on the hour.",
            "action" to "Enter",
        ),
        tokens = mapOf(
            "bg" to TokenValue.Color("#D9D4CC"),
            "surface" to TokenValue.Color("#F2EFE9"),
            "surfaceAlpha" to TokenValue.Number(100),
            "primary" to TokenValue.Color("#1A1A1A"),
            "accent" to TokenValue.Color("#E63B2E"),
            "text" to TokenValue.Color("#111111"),
            "radius" to TokenValue.Number(0),
            "blur" to TokenValue.Number(0),
            "space" to TokenValue.Number(24),
            "borderWidth" to TokenValue.Number(4),
            "font" to TokenValue.Option("mono"),
            "pressEase" to TokenValue.Option("linear"),
            "pressDuration" to TokenValue.Number(100),
        ),
        tags = listOf("brutalist", "mono"),
    ),
    Recipe(
        template = "cta_button_01",
        title = "Sunday Market",
        slots = mapOf(
            "label" to "Fill my basket",
            "secondary" to "Just looking",
        ),
        tokens = mapOf(
            "bg" to TokenValue.Color("#FFF1DC"),
            "surface" to TokenValue.Color("#FFFFFF"),
            "primary" to TokenValue.Color("#2F6B4F"),
            "accent" to TokenValue.Color("#FFC857"),
            "text" to TokenValue.Color("#22301F"),
            "radius" to TokenValue.Number(18),
            "space" to TokenValue.Number(18),
            "font" to TokenValue.Option("serif"),
        ),
        tags = listOf("playful", "warm"),
    ),
    Recipe(
        template = "cta_button_01",
        title = "Night Shift",
        slots = mapOf(
            "label" to "Clock in",
            "secondary" to "Swap my shift",
        ),
        tokens = mapOf(
            "bg" to TokenValue.Color("#10131C"),
            "surface" to TokenValue.Color("#8FA3FF"),
            "surfaceAlpha" to TokenValue.Number(12),
            "primary" to TokenValue.Color("#5B7CFA"),
            "accent" to TokenValue.Color("#7CF5D3"),
            "text" to TokenValue.Color("#E6EAFF"),
            "radius" to TokenValue.Number(10),
            "space" to TokenValue.Number(14),
            "borderWidth" to TokenValue.Number(1),
            "font" to TokenValue.Option("mono"),
            "pressEase" to TokenValue.Option("linear"),
            "pressDuration" to TokenValue.Number(90),
        ),
        tags = listOf("futuristic", "midnight"),
    ),
    Recipe(
        template = "cta_button_01",
        title = "Lemon Press",
        slots = mapOf(
            "label" to "Squeeze the day",
            "secondary" to "Not thirsty",
        ),
        tokens = mapOf(
            "bg" to TokenValue.Color("#FFFBE0"),
            "surface" to TokenValue.Color("#FFF3A3"),
            "primary" to TokenValue.Color("#FFD60A"),
            "accent" to TokenValue.Color("#FF6B35"),
            "text" to TokenValue.Color("#2A2500"),
            "radius" to TokenValue.Number(40),
            "space" to TokenValue.Number(20),
            "borderWidth" to TokenValue.Number(3),
            "pressEase" to TokenValue.Option("spring"),
        ),
        tags = listOf("playful", "fresh"),
    ),
)
