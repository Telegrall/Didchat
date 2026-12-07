// DidChat: корневой settings.
// Модули регистрируются в тот же батч, в который создаются.

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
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

rootProject.name = "didchat"

// B1 — каркас
// B2 — ядро
include(":core:common")
