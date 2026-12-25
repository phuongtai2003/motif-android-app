plugins {
    id("motif.feature.impl")
}

dependencies {
    implementation(projects.domain.generation)
    implementation(projects.domain.settings)
    implementation(libs.kotlinx.coroutines.core)
}
