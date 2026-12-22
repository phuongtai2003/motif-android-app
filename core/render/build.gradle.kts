plugins {
    id("motif.android.library")
    id("motif.android.compose")
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.domain.design)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
}
