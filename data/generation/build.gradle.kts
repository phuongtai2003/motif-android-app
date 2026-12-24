plugins {
    id("motif.android.library")
    id("motif.hilt")
}

dependencies {
    implementation(projects.domain.generation)
    implementation(projects.domain.design)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.litertlm.android)

    testImplementation(projects.core.testing)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
}
