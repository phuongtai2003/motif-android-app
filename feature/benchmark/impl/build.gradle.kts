plugins {
    id("motif.feature.impl")
}

dependencies {
    implementation(projects.domain.generation)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(projects.domain.design)
}
