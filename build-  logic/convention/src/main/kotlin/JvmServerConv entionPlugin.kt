import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/**
 * JVM-сервер (relay): Kotlin/JVM 21, JUnit5, fat-jar для Docker.
 * Никаких сторонних плагинов — всё через стандартный Gradle.
 */
class JvmServerConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.jvm")
            val libs = catalog()
            extensions.configure<KotlinJvmProjectExtension> { jvmToolchain(libs.version("java").toInt()) }
            tasks.named("test", Test::class.java) { it.useJUnitPlatform() }
            val mainClassName = (findProperty("didchat.mainClass") as String?) ?: "chat.did.relay.ApplicationKt"
            val runtimeClasspath = configurations.named("runtimeClasspath")
            val mainSourceSet = extensions.getByType<JavaPluginExtension>().sourceSets.getByName("main")
            tasks.register<Jar>("fatJar") {
                group = "build"
                description = "Исполняемый fat-jar сервера для Docker-образа"
                archiveClassifier.set("all")
                duplicatesStrategy = DuplicatesStrategy.EXCLUDE
                manifest.attributes["Main-Class"] = mainClassName
                dependsOn(mainSourceSet.output, runtimeClasspath)
                from(mainSourceSet.output)
                from(runtimeClasspath.get().filter { it.name.endsWith(".jar") }.map { zipTree(it) })
                exclude(
                    "META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA",
                    "module-info.class", "META-INF/versions/*/module-info.class",
                )
            }
        }
    }
}
