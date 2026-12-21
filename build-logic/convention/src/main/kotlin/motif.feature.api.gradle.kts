import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

// A feature's public contract: its NavKey. The ABI dump catches changes other modules depend on.
// This is a pure Kotlin module, because Kotlin ABI validation does not work in an Android library
// with built-in Kotlin (updateKotlinAbi fails there with "Cannot query the value of this provider").
plugins {
    id("motif.jvm.library")
}

kotlin {
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

dependencies {
    "implementation"(lib("androidx-navigation3-runtime"))
    "implementation"(lib("kotlinx-serialization-core"))
}
