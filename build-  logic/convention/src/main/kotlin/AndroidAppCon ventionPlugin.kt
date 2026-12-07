import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * Обёртка Android-приложения: подпись из ENV, proguard, packaging.
 * Без ENV-ключей release подписывается debug-ключом — локальная сборка не ломается.
 */
class AndroidAppConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            pluginManager.apply("org.jetbrains.kotlin.android")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
            val libs = catalog()
            extensions.configure<KotlinAndroidProjectExtension> {
                jvmToolchain(libs.version("java").toInt())
                compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
            }
            extensions.configure<ApplicationExtension> {
                namespace = "chat.did.android"
                compileSdk = libs.version("android-compileSdk").toInt()
                compileSdkMinor = libs.version("android-compileSdkMinor").toInt()
                defaultConfig {
                    applicationId = "chat.did"
                    minSdk = libs.version("android-minSdk").toInt()
                    targetSdk = libs.version("android-targetSdk").toInt()
                    versionCode = libs.version("app-versionCode").toInt()
                    versionName = libs.version("app-versionName")
                }
                val keystore = providers.environmentVariable("DIDCHAT_KEYSTORE_FILE").orNull
                if (keystore != null) {
                    signingConfigs.create("release") {
                        storeFile = file(keystore)
                        storePassword = providers.environmentVariable("DIDCHAT_KEYSTORE_PASSWORD").getOrElse("")
                        keyAlias = providers.environmentVariable("DIDCHAT_KEY_ALIAS").getOrElse("")
                        keyPassword = providers.environmentVariable("DIDCHAT_KEY_PASSWORD").getOrElse("")
                    }
                }
                buildTypes {
                    getByName("release") {
                        isMinifyEnabled = true
                        isShrinkResources = true
                        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
                        signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
                    }
                }
                buildFeatures { compose = true }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
                packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
            }
        }
    }
}
