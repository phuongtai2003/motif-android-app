plugins {
    id("motif.shared.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.navigation3.runtime)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.lifecycle.runtime.compose)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.activity.compose)
        }
    }
}
