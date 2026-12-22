plugins {
    id("motif.android.library")
    id("motif.hilt")
}

dependencies {
    implementation(projects.domain.design)
    implementation(projects.core.model)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
}
