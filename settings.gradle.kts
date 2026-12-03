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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Promotores"
include(":app")
// Genera el perfil base de :app y mide arranque y desplazamiento. Es un modulo
// de pruebas: no entra en el APK. Ver baselineprofile/build.gradle.kts.
include(":baselineprofile")
