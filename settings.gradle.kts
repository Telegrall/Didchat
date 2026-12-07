// DidChat: корневой settings.
// Модули регистрируются в тот же батч, в который создаются.
// Сейчас — только build-logic; :core:common появится в следующем файле (B2).

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google { content { includeGroupByRegex("com\\.android\\..*"); includeGroupByRegex("com\\.google\\..*"); includeGroupByRegex("androidx\\..*") } }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // Запрещаем модулям объявлять свои repositories — только корневые.
    // Исключает «работает у меня, не работает в CI».
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google { content { includeGroupByRegex("com\\.android\\..*"); includeGroupByRegex("com\\.google\\..*"); includeGroupByRegex("androidx\\..*") } }
        mavenCentral()
    }
}

rootProject.name = "didchat"
