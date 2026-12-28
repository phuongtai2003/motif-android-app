package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.domain.settings.Appearance

internal fun ComposeContentTestRule.showAppearance(
    appearance: Appearance,
    darkTheme: Boolean,
    showsSaveFailure: Boolean = false,
) = setContent { AppearancePicture(appearance, darkTheme, showsSaveFailure) }
