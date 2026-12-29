package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime

internal class TasteFakes(picks: Picks = onePickOfEach, feel: Feel = Feel()) {
    val tastes = FakeTasteRepository(picks = picks)
    val settings = FakeTasteSettingsRepository(OnboardingStep.DONE, feel)
    val templates = variedTemplates()
    val oneAtATime = OneTasteChangeAtATime()
}
