plugins {
    id("motif.android.application")
    id("motif.android.compose")
    id("motif.hilt")
    id("motif.android.screenshot")
}

android {
    defaultConfig {
        applicationId = "dev.taiphuong.motif"
        versionCode = 1
        versionName = "1.0"
    }
    signingConfigs {
        create("fakeRelease") {
            storeFile = file("keystore/fake-release.jks")
            storePassword = "fake-release"
            keyAlias = "fake-release"
            keyPassword = "fake-release"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("fakeRelease")
            optimization {
                enable = true
            }
        }
    }
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.model)
    implementation(projects.core.navigation)
    implementation(projects.data.design)
    implementation(projects.data.generation)
    implementation(projects.data.settings)
    implementation(projects.domain.design)
    implementation(projects.domain.generation)
    implementation(projects.domain.settings)
    implementation(projects.feature.feed.api)
    implementation(projects.feature.feed.impl)
    implementation(projects.feature.detail.api)
    implementation(projects.feature.detail.impl)
    implementation(projects.feature.library.api)
    implementation(projects.feature.library.impl)
    implementation(projects.feature.benchmark.impl)
    implementation(projects.feature.settings.api)
    implementation(projects.feature.settings.impl)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.compose.material3.adaptive.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.workmanager)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
    testImplementation(projects.feature.benchmark.api)
    testImplementation(libs.koin.android.test)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
}
