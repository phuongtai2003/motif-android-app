package dev.taiphuong.motif.domain.taste.model

data class Feel(val energy: Float = 0.5f, val sharpness: Float = 0.5f, val density: Float = 0.5f) {
    init {
        require(energy in 0f..1f && sharpness in 0f..1f && density in 0f..1f) {
            "Each feel slider goes from 0 to 1: $this"
        }
    }
}
