plugins {
    id("motif.shared.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.designsystem)
            implementation(projects.core.model)
            implementation(projects.core.render)
            implementation(projects.domain.design)
            implementation(projects.domain.generation)
            implementation(projects.domain.taste)
            implementation(libs.androidx.paging.common)
            implementation(libs.androidx.paging.compose)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.paging.testing)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

tasks.withType<Test>().configureEach {
    inputs.files(rootDir.resolve("data/design/assets")).withPathSensitivity(PathSensitivity.RELATIVE)
}
