// Apply after the Android application or library plugin.
plugins {
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

dependencies {
    "implementation"(lib("hilt-android"))
    "ksp"(lib("hilt-compiler"))
}

// Hilt's KSP processor can deadlock when two modules start it at the same moment in one
// Gradle daemon (seen on 21 December 2026 with Hilt 2.61 and KSP 2.3.16). Run one at a time.
val oneKspAtATime = gradle.sharedServices.registerIfAbsent("oneKspAtATime", OneKspAtATime::class) {
    maxParallelUsages.set(1)
}
tasks.matching { it.name.startsWith("ksp") }.configureEach {
    usesService(oneKspAtATime)
}
