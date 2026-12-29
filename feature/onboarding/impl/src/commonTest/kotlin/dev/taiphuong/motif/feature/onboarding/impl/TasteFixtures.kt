package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind

internal val music = Tag(TagKind.THEME, "music")
internal val travel = Tag(TagKind.THEME, "travel")
internal val minimal = Tag(TagKind.STYLE, "minimal")
internal val retro = Tag(TagKind.STYLE, "retro")
internal val playful = Tag(TagKind.STYLE, "playful")
internal val warm = Tag(TagKind.TONE, "warm")
internal val cool = Tag(TagKind.TONE, "cool")

internal val onePickOfEach = Picks(listOf(music, minimal, warm))

internal val allTemplates = listOf(musicCard03, sampler01, ctaButton01)

internal fun variedTemplates() = FakeTemplateRepository(allTemplates, presets = variedPresets)
