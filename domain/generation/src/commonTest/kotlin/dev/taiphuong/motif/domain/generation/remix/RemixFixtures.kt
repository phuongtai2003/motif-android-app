package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.STRONGEST_ACCENT_SHAPE_OPACITY
import dev.taiphuong.motif.domain.design.rule.blendColors
import dev.taiphuong.motif.domain.design.rule.colorBehindText
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.generation.arrange.colorNames
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import kotlinx.coroutines.test.TestScope

internal val originalId = DesignId(1)
internal val recipeWithBlocks = sampleBlocks.first { it.title == "Night Train" }.recipe
internal val recipeOfTemplate = Recipe(
    template = sampler01.id,
    title = "Ferry Day",
    slots = mapOf("title" to "Ferry Day", "body" to "Two bikes and a map."),
    tokens = sampler01.tokens,
    tags = listOf("travel", "minimal", "warm"),
)
internal val remixTemplates = FakeTemplateRepository(listOf(sampler01), presets = variedPresets)

internal fun tokensOf(
    colors: String,
    corners: Int,
    space: Int,
    border: Int,
    font: String,
): Map<String, TokenValue> = sampler01.tokens + colorNames.zip(colors.split(" ").map(TokenValue::Color)) + mapOf(
    "surfaceAlpha" to TokenValue.Number(100),
    "radius" to TokenValue.Number(corners),
    "space" to TokenValue.Number(space),
    "borderWidth" to TokenValue.Number(border),
    "font" to TokenValue.Option(font),
)

internal fun Map<String, TokenValue>.hex(name: String): String = (getValue(name) as TokenValue.Color).hex

internal fun Map<String, TokenValue>.lowestContrastOf(name: String): Double =
    listOf(hex("bg"), checkNotNull(colorBehindText(this))).minOf { contrastRatio(hex(name), it) }

internal fun Map<String, TokenValue>.contrastOnCircle(): Double {
    val circle = blendColors(hex("accent"), hex("bg"), STRONGEST_ACCENT_SHAPE_OPACITY)
    val opacity = (getValue("surfaceAlpha") as TokenValue.Number).value / 100.0
    return contrastRatio(hex("text"), blendColors(hex("surface"), circle, opacity))
}

internal suspend fun TestScope.remix(
    recipe: Recipe,
    wish: String,
    reply: String,
    lockedTokens: Set<String> = emptySet(),
): RemixResult {
    val engine = FakeModelEngine(defaultReply = EngineReply.Text(reply, stats = null))
    val session = ModelSession(engine, FakeModelRepository(), backgroundScope)
    val original = Design(originalId, recipe)
    val remixDesign = RemixDesign(session, FakeDesignRepository(listOf(original)), remixTemplates)
    return remixDesign(RemixRequest(originalId, recipe, isChangedByHand = false, wish, lockedTokens))
}
