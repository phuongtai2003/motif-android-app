plugins {
    id("motif.feature.impl")
}

dependencies {
    implementation(projects.feature.detail.api)
    implementation(projects.feature.benchmark.api)
    implementation(projects.feature.settings.api)
    implementation(projects.core.render)
    implementation(projects.domain.design)
    implementation(libs.kotlinx.coroutines.core)
}
