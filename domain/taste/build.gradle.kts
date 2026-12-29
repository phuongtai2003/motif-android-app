plugins {
    id("motif.shared.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.design)
        }
        commonTest.dependencies {
            implementation(projects.core.model)
            implementation(projects.core.testing)
            implementation(libs.kotlin.test)
        }
    }
}
