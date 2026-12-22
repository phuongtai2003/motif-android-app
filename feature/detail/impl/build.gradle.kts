plugins {
    id("motif.feature.impl")
}

dependencies {
    implementation(projects.core.render)
    implementation(projects.domain.design)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
}
