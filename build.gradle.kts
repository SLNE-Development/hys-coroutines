import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.shadow) apply false
}

allprojects {
    group = "dev.slne.hys.coroutines"
    version = findProperty("version") as String

    apply(plugin = rootProject.libs.plugins.kotlin.jvm.get().pluginId)

    repositories {
        mavenCentral()
    }

    plugins.withType<MavenPublishPlugin> {
        configure<PublishingExtension> {
            repositories {
                slneReleases()
            }

            publications {
                publications.create<MavenPublication>("maven") {
                    from(components["java"])
                }
            }
        }
    }
}

subprojects {
    apply(plugin = rootProject.libs.plugins.shadow.get().pluginId)

    dependencies {
        implementation(rootProject.libs.kotlin.coroutines)
    }

    tasks.withType<ShadowJar> {
        val exclusions = listOf(
            "kotlin/**",
            "org/intellij/**",
            "org/jetbrains/**",
            "META-INF/**",
            "DebugProbesKt.bin"
        )

        exclusions.forEach {
            exclude(it)
        }
    }
}

inline fun RepositoryHandler.slneReleases(crossinline block: MavenArtifactRepository.() -> Unit = {}) =
    maven("https://repo.slne.dev/repository/maven-releases/") {
        name = "maven-releases"
        credentials {
            username = System.getenv("SLNE_RELEASES_REPO_USERNAME")
            password = System.getenv("SLNE_RELEASES_REPO_PASSWORD")
        }

        block()
    }


