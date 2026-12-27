plugins {
    id("motif.shared.library")
    id("com.android.lint")
}

kotlin {
    android {
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.generation)
            implementation(projects.domain.design)
            implementation(libs.androidx.datastore.preferences)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.androidx.work.runtime)
            implementation(libs.koin.android)
            implementation(libs.koin.androidx.workmanager)
            implementation(libs.litertlm.android)
        }
        getByName("androidHostTest").dependencies {
            implementation(projects.core.testing)
            implementation(libs.androidx.work.testing)
            implementation(libs.junit)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.robolectric)
        }
    }
}

dependencies {
    constraints {
        androidMainImplementation(libs.guava) {
            because("the engine brings in guava 33.5.0, which has the vulnerability GHSA-xxph-c9ww-hj94")
        }
    }
}
