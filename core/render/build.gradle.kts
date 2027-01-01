plugins {
    id("motif.shared.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.datetime)
            implementation(projects.core.designsystem)
            implementation(projects.core.model)
            implementation(projects.domain.design)
            implementation(projects.domain.widget)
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
    inputs.files("src/commonMain/kotlin", "src/androidHostTest/swift", rootDir.resolve("data/design/assets"))
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

val compileExportedSwift = registerCompileSwift("compileExportedSwift", file("src/androidHostTest/swift"))

tasks.check { dependsOn(compileExportedSwift) }
