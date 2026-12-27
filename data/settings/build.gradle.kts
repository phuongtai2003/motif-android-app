plugins {
    id("motif.android.library")
    id("motif.hilt")
}

dependencies {
    implementation(projects.domain.settings)
    implementation(projects.core.model)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.koin.android)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
