plugins {
    id("motif.feature.api")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.model)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
        }
    }
}
