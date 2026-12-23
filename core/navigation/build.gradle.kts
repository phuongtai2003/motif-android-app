plugins {
    id("motif.android.library")
}

dependencies {
    implementation(libs.androidx.navigation3.runtime)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
}
