import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("motif.shared.library")
    id("com.android.lint")
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

val fetchCipherLibrary = registerFetchCipherLibrary()

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    targets.withType<KotlinNativeTarget>().configureEach {
        val slice = if (name == "iosArm64") "ios-arm64" else "ios-arm64_x86_64-simulator"
        val frameworkFolder = cipherLibraryFolder().resolve(slice)
        val cipherLibrary = compilations.getByName("main").cinterops.create("sqlcipher") {
            compilerOpts("-F$frameworkFolder")
        }
        tasks.named(cipherLibrary.interopProcessingTaskName) {
            dependsOn(fetchCipherLibrary)
            inputs.dir("$frameworkFolder/SQLCipher.framework/Headers").withPathSensitivity(PathSensitivity.RELATIVE)
        }
        binaries.all {
            linkerOpts("-F$frameworkFolder", "-framework", "SQLCipher", "-rpath", "$frameworkFolder")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.paging.common)
            implementation(libs.androidx.room3.paging)
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.okio)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.sqlcipher.android)
        }
        commonTest.dependencies {
            implementation(libs.androidx.paging.testing)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.sqlite.bundled.jvm)
            implementation(libs.junit)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.robolectric)
        }
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspIosArm64", libs.androidx.room3.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room3.compiler)
}

tasks.withType<Test>().configureEach {
    inputs.dir("schemas").withPathSensitivity(PathSensitivity.RELATIVE)
}
