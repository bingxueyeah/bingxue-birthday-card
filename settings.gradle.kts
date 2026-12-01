pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral { url = uri("https://repo1.maven.org/maven2") }
        gradlePluginPortal()
        maven {
            url = uri("https://artifact.bytedance.com/repository/Volcengine")
            name = "PicoPublicMaven"
        }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral { url = uri("https://repo1.maven.org/maven2") }
        maven {
            url = uri("https://artifact.bytedance.com/repository/Volcengine")
            name = "PicoPublicMaven"
        }
    }
}

rootProject.name = "BirthdayCard"

include(":app")
