pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("litert-gpu/maven") {
            content { includeVersion("com.google.ai.edge.litert", "litert-gpu", "2.5.0-gentle") }
        }
        google()
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "Motif"

include(":app")
include(":core:model")
include(":core:database")
include(":core:datastore")
include(":core:designsystem")
include(":core:navigation")
include(":core:render")
include(":core:testing")
include(":core:ui")
include(":domain:design")
include(":domain:generation")
include(":domain:practice")
include(":domain:settings")
include(":domain:taste")
include(":domain:widget")
include(":data:design")
include(":data:generation")
include(":data:practice")
include(":data:settings")
include(":data:taste")
include(":data:widget")
include(":feature:create:api")
include(":feature:create:impl")
include(":feature:feed:api")
include(":feature:feed:impl")
include(":feature:detail:api")
include(":feature:detail:impl")
include(":feature:benchmark:api")
include(":feature:benchmark:impl")
include(":feature:practice:api")
include(":feature:practice:impl")
include(":feature:settings:api")
include(":feature:settings:impl")
include(":feature:library:api")
include(":feature:library:impl")
include(":feature:onboarding:api")
include(":feature:onboarding:impl")
include(":feature:widget:api")
include(":feature:widget:impl")
include(":shared")
include(":architecture-tests")
