import elfeatures.gradle.model.ModuleSpec

plugins {
    java
    `maven-publish`
}

val spec: ModuleSpec = ext["spec"] as ModuleSpec

// the branch this was built from already said which of the two this build is, by naming the version
val isSnapshot = version.toString().endsWith("-SNAPSHOT")

java {
    toolchain.languageVersion = JavaLanguageVersion.of(spec.javaVersion)
}

tasks.register<Jar>("javadocJarStub") {
    archiveClassifier = "javadoc"
    destinationDirectory = tasks.jar.get().destinationDirectory
}

tasks.register<Jar>("sourcesJarStub") {
    archiveClassifier = "sources"
    destinationDirectory = tasks.jar.get().destinationDirectory
}

publishing {
    repositories {
        val repoPath = if (isSnapshot) "snapshots" else "releases"
        maven("https://reposilite.easylauncher.org/$repoPath/") {
            name = if (isSnapshot) "EasyLauncherSnapshots" else "EasyLauncherReleases"

            credentials {
                username = lookup("repo.username", "REPO_USERNAME", "SNAPSHOTS_REPO_USERNAME")
                password = lookup("repo.password", "REPO_PASSWORD", "SNAPSHOTS_REPO_PASSWORD")
            }
        }
    }

    publications {
        create<MavenPublication>("maven") {
            groupId = project.group.toString()
            artifactId = base.archivesName.get()
            version = project.version.toString()

            artifact(tasks[spec.publishJarTask]) {
                classifier = null
            }

            artifact(tasks["javadocJarStub"])
            artifact(tasks["sourcesJarStub"])

            pom {
                name = rootProject.name
                description = spec.mod.description
                url = spec.mod.sources

                licenses {
                    license {
                        name = "MIT License"
                        url = "https://github.com/EasyLauncherMC/ELFeatures/blob/main/LICENSE"
                    }
                }

                developers {
                    developer {
                        name = "SoKnight"
                        email = "support@easylauncher.org"
                        organization = "EasyLauncher"
                        organizationUrl = "https://easylauncher.org/"
                    }
                }

                scm {
                    connection = "scm:git:git://github.com/EasyLauncherMC/ELFeatures.git"
                    developerConnection = "scm:git:ssh://github.com:EasyLauncherMC/ELFeatures.git"
                    url = "https://github.com/EasyLauncherMC/ELFeatures/tree/main"
                }
            }
        }
    }
}

fun lookup(propertyKey: String, vararg envVariableKeys: String): String? =
    findProperty("easylauncher.$propertyKey") as? String
        ?: System.getProperty("easylauncher.$propertyKey", "").takeIf(String::isNotEmpty)
        ?: envVariableKeys.firstNotNullOfOrNull { System.getenv(it)?.takeIf(String::isNotEmpty) }
