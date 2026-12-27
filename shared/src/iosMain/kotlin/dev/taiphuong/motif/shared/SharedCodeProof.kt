package dev.taiphuong.motif.shared

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.domain.design.COLLECTION_NAME_MAX_LENGTH

fun sharedCodeProof(): String =
    "Motif has ${ColorTheme.entries.size} color themes, " +
        "and the name of a collection has at most $COLLECTION_NAME_MAX_LENGTH characters."
