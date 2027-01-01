plugins {
    id("motif.shared.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.design)
            implementation(projects.domain.generation)
            implementation(projects.domain.practice)
            implementation(projects.domain.settings)
            implementation(projects.domain.taste)
            implementation(projects.domain.widget)
            implementation(projects.core.model)
            implementation(libs.androidx.paging.common)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.datetime)
        }
        androidMain.dependencies {
            implementation(libs.junit)
        }
    }
}
