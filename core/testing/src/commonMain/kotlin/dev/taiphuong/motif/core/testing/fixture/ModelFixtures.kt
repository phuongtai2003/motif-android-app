package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.model.ModelInfo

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

val compactModel = smallModel.copy(
    name = "Compact model",
    description = "Smaller, for tests",
    fileName = "compact.model",
    sizeBytes = 1_600_000_000,
    memoryGb = 4,
)

val miniModel = compactModel.copy(name = "Mini model", fileName = "mini.model", sizeBytes = 980_000_000)

val tinyModel = compactModel.copy(name = "Tiny model", fileName = "tiny.model", sizeBytes = 340_000_000)

val smallModelFile = ModelFile(smallModel, path = "/models/small.model")

val arrangingModel = smallModel.copy(name = "Arranging model", fileName = "arranging.model", canArrange = true)
