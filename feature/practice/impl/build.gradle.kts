plugins {
    id("motif.shared.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.render)
            implementation(projects.domain.design)
            implementation(projects.domain.generation)
            implementation(projects.domain.practice)
            implementation(projects.feature.detail.api)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
