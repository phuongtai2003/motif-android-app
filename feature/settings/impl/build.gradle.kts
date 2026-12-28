plugins {
    id("motif.shared.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.generation)
            implementation(projects.domain.settings)
            implementation(projects.feature.feed.api)
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
    }
}
