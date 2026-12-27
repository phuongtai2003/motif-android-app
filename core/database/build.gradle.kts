plugins {
    id("motif.android.library")
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.room3.runtime)
    implementation(libs.androidx.sqlite)
    implementation(libs.koin.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.sqlcipher.android)
    ksp(libs.androidx.room3.compiler)

    testImplementation(libs.androidx.sqlite.bundled.jvm)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.kotlinx.serialization.json)
    testImplementation(libs.robolectric)
    testImplementation(libs.turbine)
}

tasks.withType<Test>().configureEach {
    inputs.dir("schemas").withPathSensitivity(PathSensitivity.RELATIVE)
}
