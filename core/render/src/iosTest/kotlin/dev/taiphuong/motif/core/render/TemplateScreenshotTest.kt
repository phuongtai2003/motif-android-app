package dev.taiphuong.motif.core.render

import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.render.templates.ctaButton01PreviewRecipe
import dev.taiphuong.motif.core.render.templates.musicCard03PreviewRecipe
import dev.taiphuong.motif.core.render.templates.sampler01PreviewRecipe
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.test.Test

class TemplateScreenshotTest {
    @Test
    fun ctaButton01Width280() = capture(ctaButton01PreviewRecipe, TemplateLook.WIDTH_280)

    @Test
    fun ctaButton01Width600() = capture(ctaButton01PreviewRecipe, TemplateLook.WIDTH_600)

    @Test
    fun ctaButton01Width1200() = capture(ctaButton01PreviewRecipe, TemplateLook.WIDTH_1200)

    @Test
    fun ctaButton01LargeFont() = capture(ctaButton01PreviewRecipe, TemplateLook.LARGE_FONT)

    @Test
    fun ctaButton01SmallestValues() = capture(ctaButton01PreviewRecipe, TemplateLook.SMALLEST_VALUES)

    @Test
    fun ctaButton01LargestValues() = capture(ctaButton01PreviewRecipe, TemplateLook.LARGEST_VALUES)

    @Test
    fun musicCard03Width280() = capture(musicCard03PreviewRecipe, TemplateLook.WIDTH_280)

    @Test
    fun musicCard03Width600() = capture(musicCard03PreviewRecipe, TemplateLook.WIDTH_600)

    @Test
    fun musicCard03Width1200() = capture(musicCard03PreviewRecipe, TemplateLook.WIDTH_1200)

    @Test
    fun musicCard03LargeFont() = capture(musicCard03PreviewRecipe, TemplateLook.LARGE_FONT)

    @Test
    fun musicCard03SmallestValues() = capture(musicCard03PreviewRecipe, TemplateLook.SMALLEST_VALUES)

    @Test
    fun musicCard03LargestValues() = capture(musicCard03PreviewRecipe, TemplateLook.LARGEST_VALUES)

    @Test
    fun sampler01Width280() = capture(sampler01PreviewRecipe, TemplateLook.WIDTH_280)

    @Test
    fun sampler01Width600() = capture(sampler01PreviewRecipe, TemplateLook.WIDTH_600)

    @Test
    fun sampler01Width1200() = capture(sampler01PreviewRecipe, TemplateLook.WIDTH_1200)

    @Test
    fun sampler01LargeFont() = capture(sampler01PreviewRecipe, TemplateLook.LARGE_FONT)

    @Test
    fun sampler01SmallestValues() = capture(sampler01PreviewRecipe, TemplateLook.SMALLEST_VALUES)

    @Test
    fun sampler01LargestValues() = capture(sampler01PreviewRecipe, TemplateLook.LARGEST_VALUES)

    private fun capture(defaults: Recipe, look: TemplateLook) = iosPicture(
        name = look.pictureName(defaults.template),
        widthDp = look.widthDp,
        heightDp = look.heightDp,
        density = 2f,
        fontScale = look.fontScale,
    ) {
        MotifTheme(darkTheme = false) { DesignView(look.recipeOf(defaults), highlightedToken = null) }
    }
}
