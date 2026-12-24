plugins {
    id("motif.feature.impl")
}

dependencies {
    implementation(projects.domain.settings)
    implementation(libs.kotlinx.coroutines.core)
}
