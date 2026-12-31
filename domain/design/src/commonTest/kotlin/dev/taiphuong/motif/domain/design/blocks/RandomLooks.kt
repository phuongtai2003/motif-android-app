package dev.taiphuong.motif.domain.design.blocks

import kotlin.random.Random

internal fun BlockArrangement.withRandomLooks(random: Random): BlockArrangement =
    copy(looks = kinds.associateWith { it.looks.random(random) })
