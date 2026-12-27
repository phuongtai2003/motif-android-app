import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    id("motif.shared.library")
}

kotlin {
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()

    sourceSets {
        commonMain.dependencies {
            implementation(lib("androidx-navigation3-runtime"))
            implementation(lib("kotlinx-serialization-core"))
        }
    }
}
