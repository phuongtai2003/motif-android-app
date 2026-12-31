import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeTest

plugins {
    id("motif.shared.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("io.github.takahirom.roborazzi")
    id("com.android.lint")
}

kotlin {
    android {
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(lib("compose-runtime"))
            implementation(lib("compose-foundation"))
            implementation(lib("compose-ui"))
            implementation(lib("compose-material3"))
            implementation(lib("compose-resources"))
            implementation(lib("compose-ui-tooling-preview"))
        }
        androidMain.dependencies {
            implementation(project.dependencies.platform(lib("androidx-compose-bom")))
        }
        iosTest.dependencies {
            implementation(lib("kotlin-test"))
            implementation(lib("compose-ui-test"))
            implementation(lib("roborazzi-compose-ios"))
        }
        getByName("androidHostTest").dependencies {
            implementation(project.dependencies.platform(lib("androidx-compose-bom")))
            implementation(lib("androidx-compose-ui-test-junit4"))
            implementation(lib("androidx-compose-ui-test-manifest"))
            implementation(lib("junit"))
            implementation(lib("kotlin-test"))
            implementation(lib("robolectric"))
            implementation(lib("roborazzi"))
            implementation(lib("roborazzi-compose"))
            implementation(lib("roborazzi-junit-rule"))
        }
    }
}

compose.resources {
    packageOfResClass = motifNamespace()
}

roborazzi {
    outputDir.set(file("src/screenshots"))
    @OptIn(ExperimentalRoborazziApi::class)
    separateOutputDirs.set(true)
}

dependencies {
    "androidRuntimeClasspath"(lib("compose-ui-tooling"))

    constraints {
        "androidMainImplementation"(lib("androidx-graphics-shapes")) {
            because("Compose Multiplatform brings in 1.1.0, which draws the round and flower shapes differently")
        }
    }
}

tasks.withType<KotlinNativeTest>().configureEach { args = listOf("-AppleLanguages", "(en-US)") }

tasks.register("recordRoborazziDebug") { dependsOn("recordRoborazziAndroidHostTest") }

tasks.register("verifyRoborazziDebug") { dependsOn("verifyRoborazziAndroidHostTest") }
