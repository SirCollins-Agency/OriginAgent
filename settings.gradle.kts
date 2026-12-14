pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // QVAC's preview SDK is published as a Maven archive on GitHub Releases,
        // not Maven Central. The archive is vendored under third_party/ so a
        // release build is reproducible and does not depend on JitPack uptime.
        maven {
            url = uri("third_party/qvac-maven")
            content { includeGroup("io.tether") }
        }
        // QVAC's Bare bindings are JitPack-only today. JitPack uses one group
        // per repository, e.g. com.github.holepunchto.bare-rpc-kotlin.
        maven {
            url = uri("https://jitpack.io")
            content { includeGroupByRegex("com\\.github\\.holepunchto(\\..*)?") }
        }
    }
}

rootProject.name = "OriginAgent"
include(":app")
