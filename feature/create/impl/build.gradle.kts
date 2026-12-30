plugins {
    id("motif.shared.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.render)
            implementation(projects.core.ui)
            implementation(projects.domain.design)
            implementation(projects.domain.generation)
            implementation(projects.domain.taste)
            implementation(projects.feature.detail.api)
            implementation(projects.feature.settings.api)
            implementation(libs.androidx.navigationevent.compose)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
