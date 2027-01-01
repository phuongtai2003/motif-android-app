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
            implementation(projects.domain.generation)
            implementation(projects.domain.taste)
            implementation(libs.androidx.paging.common)
            implementation(libs.androidx.paging.compose)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(projects.core.render)
            implementation(libs.androidx.paging.testing)
        }
    }
}
