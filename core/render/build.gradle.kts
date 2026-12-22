plugins {
    id("motif.android.library")
    id("motif.android.compose")
    id("motif.android.screenshot")
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.domain.design)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.serialization.json)
}

tasks.withType<Test>().configureEach {
    inputs.files("src/main/kotlin", rootDir.resolve("data/design/src/main/assets"))
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
