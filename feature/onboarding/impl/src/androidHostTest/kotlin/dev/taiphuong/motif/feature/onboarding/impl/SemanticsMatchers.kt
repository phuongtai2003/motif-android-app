package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher

internal val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
