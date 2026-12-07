import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jlleitschuh.gradle.ktlint.KtlintExtension

/**
 * detekt + ktlint: единый quality-гейт для всех модулей.
 * Конфигурация — в config/detekt/detekt.yml и .editorconfig.
 */
class QualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("io.gitlab.arturbosch.detekt")
            pluginManager.apply("org.jlleitschuh.gradle.ktlint")
            extensions.configure<DetektExtension> {
                buildUponDefaultConfig = true
                config.setFrom(rootProject.files("config/detekt/detekt.yml"))
            }
            extensions.configure<KtlintExtension> {
                version.set(catalog().version("ktlint-engine"))
            }
            dependencies.add("detektPlugins", catalog().findLibrary("detekt-formatting").get())
            tasks.withType<Detekt>().configureEach {
                jvmTarget = "17"
                // Покрываем все source sets KMP (commonMain/jvmMain/...), а не только jvm.
                setSource(files("src"))
            }
        }
    }
}
