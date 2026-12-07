// core/common: базовые утилиты, Result, Ids, Clock, Logger, EventBus.
// Все зависимости — из единого каталога gradle/libs.versions.toml.

plugins {
    id("didchat.kmp.library")
    id("didchat.quality")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Публичные зависимости — переиспользуются другими модулями
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.serialization.json)
            api(libs.koin.core)
            // Внутренние зависимости
            implementation(libs.atomicfu)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}
