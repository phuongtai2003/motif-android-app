package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.domain.generation.ModelFile
import dev.taiphuong.motif.domain.generation.ModelInfo

val smallModel = ModelInfo(
    name = "Small model",
    description = "Fast, for tests",
    repository = "motif/small",
    revision = "c".repeat(40),
    fileName = "small.model",
    sizeBytes = 2_480_000_000,
    sha256 = "a".repeat(64),
    memoryGb = 8,
    canBeRecommended = true,
)

val largeModel = ModelInfo(
    name = "Large model",
    description = "Better, for tests",
    repository = "motif/large",
    revision = "c".repeat(40),
    fileName = "large.model",
    sizeBytes = 3_490_000_000,
    sha256 = "b".repeat(64),
    memoryGb = 12,
)

val smallModelFile = ModelFile(smallModel, path = "/models/small.model")
