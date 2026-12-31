import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("motif.shared.library")
    id("com.android.lint")
}

val fetchEngineLibrary = registerFetchEngineLibrary()

val generateModelList = tasks.register("generateModelList") {
    val modelList = layout.projectDirectory.file("models.json")
    val generatedSources = layout.buildDirectory.dir("generated/modelList/kotlin")
    inputs.file(modelList)
    outputs.dir(generatedSources)
    doLast {
        val json = modelList.asFile.readText().replace("$", "\${'$'}")
        generatedSources.get().file("ModelListJson.kt").asFile.writeText(
            "package dev.taiphuong.motif.data.generation\n\n" +
                "internal const val MODEL_LIST_JSON = \"\"\"$json\"\"\"\n",
        )
    }
}

kotlin {
    android {
        androidResources { enable = true }
    }

    targets.withType<KotlinNativeTarget>().configureEach {
        val slice = if (name == "iosArm64") "ios-arm64" else "ios-arm64-simulator"
        val frameworkFolder = engineLibraryFolder().resolve(slice)
        val engineLibrary = compilations.getByName("main").cinterops.create("litertlm") {
            compilerOpts("-F$frameworkFolder")
        }
        tasks.named(engineLibrary.interopProcessingTaskName) {
            dependsOn(fetchEngineLibrary)
            inputs.dir("$frameworkFolder/CLiteRTLM.framework/Headers").withPathSensitivity(PathSensitivity.RELATIVE)
        }
        binaries.all {
            linkerOpts("-F$frameworkFolder", "-framework", "CLiteRTLM", "-rpath", "$frameworkFolder")
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateModelList)
            dependencies {
                implementation(projects.domain.generation)
                implementation(projects.domain.design)
                implementation(libs.androidx.datastore.preferences)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.okio)
            }
        }
        androidMain.dependencies {
            implementation(libs.androidx.work.runtime)
            implementation(libs.koin.android)
            implementation(libs.koin.androidx.workmanager)
            implementation(libs.litertlm.android)
        }
        iosMain.dependencies {
            implementation(projects.core.datastore)
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
            implementation(projects.domain.taste)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.work.testing)
            implementation(libs.junit)
            implementation(libs.robolectric)
        }
    }
}

dependencies {
    constraints {
        androidMainImplementation(libs.litert.gpu) {
            because("the official one freezes the screen for 1.5 seconds when the model loads, see litert-gpu/README.md")
        }
        androidMainImplementation(libs.guava) {
            because("the engine brings in guava 33.5.0, which has the vulnerability GHSA-xxph-c9ww-hj94")
        }
    }
}
