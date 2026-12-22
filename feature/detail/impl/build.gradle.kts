plugins {
    id("motif.feature.impl")
}

dependencies {
    implementation(projects.core.render)
    implementation(projects.domain.design)
    implementation(libs.kotlinx.coroutines.core)
}
