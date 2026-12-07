// build-logic/convention: convention-плагины для всего репозитория.
// Все зависимости — compileOnly: реальные плагины уже в classpath через корневой
// build.gradle.kts (alias(libs.plugins.*) apply false).

plugins {
    `kotlin-dsl`
}

group = "chat.did.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.composeCompiler.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "didchat.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("kmpCompose") {
            id = "didchat.kmp.compose"
            implementationClass = "KmpComposeConventionPlugin"
        }
        register("androidApp") {
            id = "didchat.android.app"
            implementationClass = "AndroidAppConventionPlugin"
        }
        register("jvmServer") {
            id = "didchat.jvm.server"
            implementationClass = "JvmServerConventionPlugin"
        }
        register("quality") {
            id = "didchat.quality"
            implementationClass = "QualityConventionPlugin"
        }
    }
}
