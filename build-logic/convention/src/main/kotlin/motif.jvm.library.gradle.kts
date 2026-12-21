import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pure Kotlin module, used by the domain layer.
// The serialization plugin only acts on @Serializable classes, such as DesignId.
plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// Android modules read these class files, so the target must match theirs.
java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}
