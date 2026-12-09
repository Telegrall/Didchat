// core/model: доменные модели, общие для всех фич и транспортов.
// Никакой бизнес-логики — только данные и сериализация.

plugins {
    id("didchat.kmp.library")
    id("didchat.quality")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Базовые утилиты: DidResult, Ids, Clock, Bytes
            api(project(":core:common"))
            // Сериализация для протокола и БД
            api(libs.kotlinx.serialization.json)
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
