import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("motif.jvm.library")
}

// Konsist needs Java 17. Nothing depends on this module, so it can use a newer target than the rest.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation(libs.konsist)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
}

// The rules read every module's sources, so a change anywhere must rerun them.
tasks.test {
    inputs.files(
        fileTree(rootDir) {
            include("**/*.kt", "**/*.kts", "**/src/main/res/**/strings.xml")
            exclude("**/build/**", "**/.gradle/**", "**/.kotlin/**")
        },
    ).withPathSensitivity(PathSensitivity.RELATIVE)
}
