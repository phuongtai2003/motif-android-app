plugins {
    id("motif.android.library")
    id("motif.hilt")
}

dependencies {
    implementation(projects.core.database)
    implementation(projects.domain.design)
    implementation(projects.core.model)
    implementation(libs.koin.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(projects.core.testing)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.withType<Test>().configureEach {
    inputs.dir("src/main/assets").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.files("../../docs/sample-prompts.md").withPathSensitivity(PathSensitivity.RELATIVE)
}
