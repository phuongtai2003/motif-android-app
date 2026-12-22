plugins {
    id("motif.android.library")
    id("motif.android.compose")
}

dependencies {
    implementation(libs.haze)
    implementation(libs.haze.blur)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
}
