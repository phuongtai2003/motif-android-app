package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.rule.softenAccentBehindText

internal fun TemplateManifest.filledWith(planned: Recipe): TemplateManifest = copy(
    slots = slots.mapValues { (name, slot) -> slot.copy(default = planned.slots.getValue(name)) },
    tokens = planned.tokens,
)

internal fun Recipe.completedWith(reply: Recipe): Recipe =
    copy(
        title = reply.title,
        slots = slots + reply.slots,
        tokens = softenAccentBehindText(tokens + reply.tokens),
    )
