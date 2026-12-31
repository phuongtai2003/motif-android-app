plugins {
    id("motif.shared.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.settings)
            implementation(projects.core.datastore)
            implementation(projects.core.model)
            implementation(libs.androidx.datastore.preferences)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.okio)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
        }
        iosMain.dependencies {
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
        }
    }
}
