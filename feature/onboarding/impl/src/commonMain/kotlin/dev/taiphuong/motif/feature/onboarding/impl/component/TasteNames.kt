package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.ui.taste.displayNames
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val Tag.displayName: StringResource get() = kind.displayNames.getValue(name)

@Composable
internal fun namesOf(kind: TagKind, picks: Picks): String =
    picks.namesOf(kind).map { stringResource(kind.displayNames.getValue(it)) }.joinToString()
