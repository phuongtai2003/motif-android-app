package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher.Companion.expectValue

internal val isButton = expectValue(SemanticsProperties.Role, Role.Button)
