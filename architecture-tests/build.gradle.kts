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
// A folder named build is a module's output, except inside src, where it is a package.
tasks.test {
    inputs.files(
        fileTree(rootDir) {
            include("**/*.kt", "**/*.kts", "**/*.java", "**/src/**/strings.xml", "data/generation/models.json")
            include(
                "gradle/libs.versions.toml",
                "litert-gpu/build.sh",
                "**/*.pro",
                "**/*.keep",
                "**/src/**/AndroidManifest.xml",
            )
            include("**/*.swift", "**/project.pbxproj", "**/*.def")
            include("**/src/screenshots/**/*.png")
            include("**/*.plist", "**/*.xcconfig", "**/*.entitlements")
            exclude("**/.gradle/**", "**/.kotlin/**", "engine/**", "cipher/**")
            exclude { it.name == "build" && "src" !in it.relativePath.segments }
        },
    ).withPathSensitivity(PathSensitivity.RELATIVE)
}
