plugins {
    id("motif.shared.library")
    id("com.android.lint")
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.room3.runtime)
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.sqlite)
            implementation(libs.koin.android)
            implementation(libs.sqlcipher.android)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.sqlite.bundled.jvm)
            implementation(libs.junit)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.robolectric)
            implementation(libs.turbine)
        }
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
}

tasks.withType<Test>().configureEach {
    inputs.dir("schemas").withPathSensitivity(PathSensitivity.RELATIVE)
}
