plugins {
    id("motif.android.library")
    id("motif.android.compose")
    id("motif.android.screenshot")
}

dependencies {
    implementation(projects.core.model)
    implementation(libs.haze)
    implementation(libs.haze.blur)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
}
