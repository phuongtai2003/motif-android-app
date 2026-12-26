plugins {
    id("motif.android.library")
    id("motif.android.compose")
    id("motif.android.screenshot")
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.model)
    implementation(projects.core.render)
    implementation(projects.domain.design)

    testImplementation(projects.core.testing)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
}
