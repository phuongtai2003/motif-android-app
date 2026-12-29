plugins {
    id("motif.shared.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.render)
            implementation(projects.core.ui)
            implementation(projects.domain.design)
            implementation(projects.domain.generation)
            implementation(projects.domain.taste)
            implementation(projects.feature.feed.api)
            implementation(projects.feature.settings.api)
            implementation(libs.androidx.navigationevent.compose)
            implementation(libs.kotlinx.coroutines.core)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

tasks.withType<Test>().configureEach {
    forkEvery = 10
    inputs.files(rootDir.resolve("data/design/assets")).withPathSensitivity(PathSensitivity.RELATIVE)
}
