plugins {
    id("motif.feature.impl")
}

dependencies {
    implementation(projects.domain.generation)
    implementation(projects.domain.settings)
    implementation(projects.feature.feed.api)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
}
