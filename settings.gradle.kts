pluginManagement {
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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "GigaFlow"
include(":app")

include(":core:common")
include(":core:network")
include(":core:ui")
include(":core:database")
include(":core:mvi")
include(":feature:auth:api")
include(":feature:auth:impl")
include(":feature:chat:impl")
include(":feature:chat:api")
include(":feature:profile:impl")
include(":feature:profile:api")