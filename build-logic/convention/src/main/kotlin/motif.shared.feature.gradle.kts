plugins {
    id("motif.shared.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(path.removeSuffix(":impl") + ":api"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:navigation"))
            implementation(project(":core:model"))
            implementation(lib("jetbrains-lifecycle-runtime-compose"))
            implementation(lib("jetbrains-lifecycle-viewmodel-compose"))
            implementation(lib("androidx-navigation3-runtime"))
            implementation(lib("koin-compose-viewmodel"))
        }
        androidMain.dependencies {
            implementation(lib("androidx-lifecycle-runtime-compose"))
            implementation(lib("androidx-lifecycle-viewmodel-compose"))
        }
        commonTest.dependencies {
            implementation(project(":core:testing"))
            implementation(lib("kotlin-test"))
            implementation(lib("kotlinx-coroutines-test"))
            implementation(lib("turbine"))
        }
    }
}
