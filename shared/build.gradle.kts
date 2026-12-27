plugins {
    id("org.jetbrains.kotlin.multiplatform")
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        iosMain.dependencies {
            implementation(projects.core.model)
            implementation(projects.domain.design)
            implementation(projects.domain.generation)
            implementation(projects.data.design)
            implementation(projects.data.generation)
            implementation(projects.data.settings)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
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
