package dev.taiphuong.motif.core.model

import kotlin.jvm.JvmInline
import kotlinx.serialization.Serializable

@Serializable
@JvmInline
value class DesignId(val value: Long)
