plugins {
    id("motif.shared.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.designsystem)
            implementation(projects.core.model)
            implementation(projects.domain.design)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.haze.blur)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

tasks.withType<Test>().configureEach {
    inputs.files("src/commonMain/kotlin", rootDir.resolve("data/design/assets"))
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
