import com.android.build.api.dsl.CommonExtension

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure(CommonExtension::class.java) {
    buildFeatures.compose = true
}

dependencies {
    "implementation"(platform(lib("androidx-compose-bom")))
    "implementation"(lib("androidx-compose-ui"))
    "implementation"(lib("androidx-compose-material3"))
    "implementation"(lib("androidx-compose-ui-tooling-preview"))
    "implementation"(lib("compose-resources"))
    "debugImplementation"(lib("androidx-compose-ui-tooling"))

    constraints {
        "implementation"(lib("androidx-graphics-shapes")) {
            because("Koin brings in 1.1.0, which draws the round and flower shapes differently")
        }
    }
}
