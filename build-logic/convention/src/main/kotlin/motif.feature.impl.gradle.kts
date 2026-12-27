// A feature's screens, ViewModels and entry builder.
plugins {
    id("motif.android.library")
    id("motif.android.compose")
    id("motif.hilt")
    id("motif.android.screenshot")
}

dependencies {
    "implementation"(project(path.removeSuffix(":impl") + ":api"))
    "implementation"(project(":core:designsystem"))
    "implementation"(project(":core:navigation"))
    "implementation"(project(":core:model"))
    "implementation"(lib("androidx-lifecycle-runtime-compose"))
    "implementation"(lib("androidx-lifecycle-viewmodel-compose"))
    "implementation"(lib("androidx-navigation3-runtime"))
    "implementation"(lib("androidx-hilt-lifecycle-viewmodel-compose"))
    "implementation"(lib("koin-compose-viewmodel"))

    "testImplementation"(project(":core:testing"))
    "testImplementation"(lib("junit"))
    "testImplementation"(lib("kotlin-test"))
    "testImplementation"(lib("kotlinx-coroutines-test"))
    "testImplementation"(lib("turbine"))
}
