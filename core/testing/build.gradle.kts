plugins {
    id("motif.shared.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.design)
            implementation(projects.domain.generation)
            implementation(projects.domain.settings)
            implementation(projects.domain.taste)
            implementation(projects.core.model)
            implementation(libs.androidx.paging.common)
            implementation(libs.kotlinx.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.junit)
        }
    }
}
