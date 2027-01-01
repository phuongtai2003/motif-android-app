import org.jetbrains.kotlin.gradle.plugin.mpp.TestExecutable

plugins {
    id("motif.shared.compose")
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    iosSimulatorArm64().binaries.withType<TestExecutable>().configureEach {
        val libraries = listOf(
            engineLibraryFolder().resolve("ios-arm64-simulator") to "CLiteRTLM",
            cipherLibraryFolder().resolve("ios-arm64_x86_64-simulator") to "SQLCipher",
        )
        libraries.forEach { (folder, framework) ->
            linkerOpts("-F$folder", "-framework", framework, "-rpath", "$folder")
        }
        linkTaskProvider.configure {
            dependsOn(":data:generation:fetchEngineLibrary", ":core:database:fetchCipherLibrary")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.designsystem)
            implementation(projects.core.model)
            implementation(projects.core.navigation)
            implementation(projects.data.design)
            implementation(projects.data.generation)
            implementation(projects.data.practice)
            implementation(projects.data.settings)
            implementation(projects.data.taste)
            implementation(projects.data.widget)
            implementation(projects.domain.design)
            implementation(projects.domain.generation)
            implementation(projects.domain.practice)
            implementation(projects.domain.settings)
            implementation(projects.domain.taste)
            implementation(projects.domain.widget)
            implementation(projects.feature.benchmark.impl)
            implementation(projects.feature.create.api)
            implementation(projects.feature.create.impl)
            implementation(projects.feature.detail.api)
            implementation(projects.feature.detail.impl)
            implementation(projects.feature.feed.api)
            implementation(projects.feature.feed.impl)
            implementation(projects.feature.library.api)
            implementation(projects.feature.library.impl)
            implementation(projects.feature.onboarding.api)
            implementation(projects.feature.onboarding.impl)
            implementation(projects.feature.practice.api)
            implementation(projects.feature.practice.impl)
            implementation(projects.feature.settings.api)
            implementation(projects.feature.settings.impl)
            implementation(projects.feature.widget.api)
            implementation(projects.feature.widget.impl)
            implementation(libs.androidx.navigation3.runtime)
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material3.adaptive.navigation3)
            implementation(libs.compose.material3.adaptive.navigation.suite)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.navigation3)
            implementation(libs.jetbrains.navigation3.ui)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.navigation3.ui)
        }
        iosMain.dependencies {
            implementation(projects.feature.benchmark.api)
            implementation(libs.kotlinx.serialization.core)
        }
        getByName("androidHostTest").dependencies {
            implementation(projects.feature.benchmark.api)
            implementation(libs.androidx.activity.compose)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.datetime)
        }
    }
}

fun registerEmbedForXcode(taskName: String, fetchTask: String, library: File, simulatorSlice: String) =
    tasks.register<Sync>(taskName) {
        val sliceByPlatform = mapOf("iphoneos" to "ios-arm64", "iphonesimulator" to simulatorSlice)
        val slice = providers.environmentVariable("PLATFORM_NAME").map { sliceByPlatform.getValue(it) }
        val buildFolder = providers.environmentVariable("TARGET_BUILD_DIR")
        val frameworksFolder = providers.environmentVariable("FRAMEWORKS_FOLDER_PATH")
        val framework = "${library.nameWithoutExtension}.framework"
        dependsOn(fetchTask)
        from(slice.map { library.resolve("$it/$framework") })
        into(buildFolder.zip(frameworksFolder) { build, frameworks -> "$build/$frameworks/$framework" })
    }

registerEmbedForXcode(
    taskName = "embedEngineForXcode",
    fetchTask = ":data:generation:fetchEngineLibrary",
    library = engineLibraryFolder(),
    simulatorSlice = "ios-arm64-simulator",
)

registerEmbedForXcode(
    taskName = "embedCipherForXcode",
    fetchTask = ":core:database:fetchCipherLibrary",
    library = cipherLibraryFolder(),
    simulatorSlice = "ios-arm64_x86_64-simulator",
)

tasks.check {
    dependsOn("linkDebugFrameworkIosArm64", "linkDebugFrameworkIosSimulatorArm64")
}
