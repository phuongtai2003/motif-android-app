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
        withHostTest { isIncludeAndroidResources = true }
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }
    iosArm64()
    iosSimulatorArm64()
}

if (path.startsWith(":domain:") || path.startsWith(":data:")) apply(plugin = "motif.coverage")

tasks.register("test") { dependsOn("testAndroidHostTest") }

tasks.check { dependsOn("compileKotlinIosArm64") }
