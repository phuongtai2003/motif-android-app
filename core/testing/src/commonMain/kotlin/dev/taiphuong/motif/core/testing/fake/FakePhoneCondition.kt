package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.domain.generation.engine.PhoneCondition
import dev.taiphuong.motif.domain.generation.engine.RestReason

class FakePhoneCondition(var reason: RestReason? = null) : PhoneCondition {
    override fun reasonToRest(): RestReason? = reason
}
