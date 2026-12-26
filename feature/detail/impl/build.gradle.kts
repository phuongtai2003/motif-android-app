plugins {
    id("motif.feature.impl")
}

dependencies {
    implementation(projects.core.render)
    implementation(projects.core.ui)
    implementation(projects.domain.design)
    implementation(projects.feature.library.api)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.kotlinx.coroutines.core)
}
