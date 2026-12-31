package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.domain.design.blocks.BlockArrangement

data class ReadyMade(val theme: String, val subject: String, val title: String, val blocks: BlockArrangement)
