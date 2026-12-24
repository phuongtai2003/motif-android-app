plugins {
    id("motif.jvm.library")
}

dependencies {
    implementation(projects.domain.design)
    implementation(projects.domain.generation)
    implementation(projects.domain.settings)
    implementation(projects.core.model)
    implementation(libs.junit)
    implementation(libs.kotlinx.coroutines.test)
}
