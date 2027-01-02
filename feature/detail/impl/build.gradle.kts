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
            implementation(projects.domain.widget)
            implementation(projects.feature.feed.api)
            implementation(projects.feature.library.api)
            implementation(projects.feature.settings.api)
            implementation(projects.feature.widget.api)
            implementation(libs.androidx.navigationevent.compose)
            implementation(libs.compose.material3.adaptive)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.datetime)
        }
    }
}
