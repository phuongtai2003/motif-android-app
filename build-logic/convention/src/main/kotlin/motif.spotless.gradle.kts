plugins {
    base
    id("com.diffplug.spotless")
}

val ktlintVersion = lib("ktlint").get().version

spotless {
    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**", ".claude/**", "core/render/src/androidHostTest/kotlin/exported/**")
        ktlint(ktlintVersion)
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude("**/build/**", ".claude/**")
        ktlint(ktlintVersion)
    }
}
