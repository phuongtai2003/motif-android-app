plugins {
    id("motif.jvm.library")
}

dependencies {
    implementation(projects.domain.design)
    implementation(projects.core.model)
    implementation(libs.junit)
    implementation(libs.kotlinx.coroutines.test)
}
