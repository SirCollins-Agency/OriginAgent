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

    // QVAC's preview SDK is published as a Maven archive on GitHub Releases,
    // not Maven Central. The ~52 MB tree is too large to keep in git, so it is
    // fetched once into third_party/qvac-maven and verified against Tether's
    // published SHA-256. CI and fresh clones bootstrap automatically; an
    // already-populated tree is never downloaded again.
    val qvacAar = file(
        "third_party/qvac-maven/io/tether/qvac-sdk-android-llm/0.26.0/" +
            "qvac-sdk-android-llm-0.26.0.aar",
    )
    if (!qvacAar.isFile) {
        val script = file("scripts/fetch-qvac.sh")
        logger.lifecycle("QVAC runtime missing; running ${script.name}")
        val process = ProcessBuilder("sh", script.absolutePath)
            .inheritIO()
            .start()
        val exit = process.waitFor()
        check(exit == 0 && qvacAar.isFile) {
            "QVAC bootstrap failed (exit $exit). Run sh scripts/fetch-qvac.sh manually."
        }
    }

    repositories {
        google()
        mavenCentral()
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
