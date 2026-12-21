import com.android.build.api.dsl.CommonExtension

// Roborazzi screenshot tests that run on the computer with Robolectric.
plugins {
    id("io.github.takahirom.roborazzi")
}

extensions.configure(CommonExtension::class.java) {
    testOptions.unitTests.isIncludeAndroidResources = true
}

roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

dependencies {
    "testImplementation"(platform(lib("androidx-compose-bom")))
    "testImplementation"(lib("androidx-compose-ui-test-junit4"))
    "testImplementation"(lib("junit"))
    "testImplementation"(lib("robolectric"))
    "testImplementation"(lib("roborazzi"))
    "testImplementation"(lib("roborazzi-compose"))
    "testImplementation"(lib("roborazzi-junit-rule"))
    "debugImplementation"(lib("androidx-compose-ui-test-manifest"))
}
