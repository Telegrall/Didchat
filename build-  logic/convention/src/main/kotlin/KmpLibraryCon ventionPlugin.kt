import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Общий KMP-сетап для core/*, feature/*, ui/*: androidTarget + jvm + wasmJs.
 * JVM 21 — desktop и тесты; Android — bytecode 17 (minSdk 24), SDK 37.1.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.multiplatform")
            pluginManager.apply("com.android.library")
            val libs = catalog()
            extensions.configure<KotlinMultiplatformExtension> {
                jvmToolchain(libs.version("java").toInt())
                androidTarget {
                    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
                    publishLibraryVariants("release")
                }
                jvm {
                    testRuns.named("test") { executionTask.configure { it.useJUnitPlatform() } }
                }
                @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
                wasmJs {
                    browser {
                        // Браузерные тесты включим в CI (B22); локально гоняем JVM.
                        testTask { it.enabled = false }
                    }
                }
            }
            extensions.configure<LibraryExtension> {
                namespace = "chat.did" + path.removePrefix(":").replace(':', '.')
                compileSdk = libs.version("android-compileSdk").toInt()
                compileSdkMinor = libs.version("android-compileSdkMinor").toInt()
                defaultConfig { minSdk = libs.version("android-minSdk").toInt() }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
            }
        }
    }
}

/** Доступ к version catalog из convention-плагинов. */
internal fun Project.catalog(): VersionCatalog =
    extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.version(alias: String): String =
    findVersion(alias).get().requiredVersion
