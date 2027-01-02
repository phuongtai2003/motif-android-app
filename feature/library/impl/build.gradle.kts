plugins {
    id("motif.shared.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.detail.api)
            implementation(projects.feature.widget.api)
            implementation(projects.core.ui)
            implementation(projects.domain.design)
            implementation(projects.domain.taste)
            implementation(projects.domain.widget)
            implementation(libs.androidx.paging.common)
            implementation(libs.androidx.paging.compose)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.androidx.paging.testing)
        }
    }
}
