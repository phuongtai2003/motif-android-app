plugins {
    id("motif.shared.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.model)
            implementation(libs.haze)
            implementation(libs.haze.blur)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
