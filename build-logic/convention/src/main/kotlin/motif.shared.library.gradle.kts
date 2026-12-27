import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    android {
        namespace = motifNamespace()
        compileSdk { version = release(COMPILE_SDK) { minorApiLevel = COMPILE_SDK_MINOR } }
        minSdk = MIN_SDK
        withHostTest {}
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }

    sourceSets {
        commonMain { kotlin.srcDir("src/main/kotlin") }
        commonTest { kotlin.srcDir("src/test/kotlin") }
    }
}

tasks.register("test") { dependsOn("testAndroidHostTest") }
