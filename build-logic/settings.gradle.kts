// build-logic: отдельный билд для convention-плагинов.
// Подключается из корневого settings через pluginManagement.includeBuild().

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "build-logic"

include(":convention")
