plugins {
    id("motif.shared.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.detail.api)
            implementation(projects.feature.benchmark.api)
            implementation(projects.feature.library.api)
            implementation(projects.feature.settings.api)
            implementation(projects.core.ui)
            implementation(projects.domain.design)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
