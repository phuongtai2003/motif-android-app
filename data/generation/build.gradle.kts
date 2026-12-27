plugins {
    id("motif.android.library")
    id("motif.hilt")
}

android {
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    implementation(projects.domain.generation)
    implementation(projects.domain.design)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.work.runtime)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.workmanager)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.litertlm.android)
    ksp(libs.androidx.hilt.compiler)

    constraints {
        implementation(libs.guava) {
            because("the engine brings in guava 33.5.0, which has the vulnerability GHSA-xxph-c9ww-hj94")
        }
    }

    testImplementation(projects.core.testing)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}
