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
            implementation(projects.data.generation)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}

tasks.register<Sync>("embedEngineForXcode") {
    val library = engineLibraryFolder()
    val sliceByPlatform = mapOf("iphoneos" to "ios-arm64", "iphonesimulator" to "ios-arm64-simulator")
    val slice = providers.environmentVariable("PLATFORM_NAME").map { sliceByPlatform.getValue(it) }
    val buildFolder = providers.environmentVariable("TARGET_BUILD_DIR")
    val frameworksFolder = providers.environmentVariable("FRAMEWORKS_FOLDER_PATH")
    dependsOn(":data:generation:fetchEngineLibrary")
    from(slice.map { library.resolve("$it/CLiteRTLM.framework") })
    into(buildFolder.zip(frameworksFolder) { build, frameworks -> "$build/$frameworks/CLiteRTLM.framework" })
}

tasks.check {
    dependsOn("linkDebugFrameworkIosArm64", "linkDebugFrameworkIosSimulatorArm64")
}
