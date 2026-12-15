import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Release signing is read from a local, gitignored keystore.properties or from
// environment variables supplied by CI. When neither is present the release
// build falls back to the debug key so a fresh clone still produces an APK.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun signingValue(property: String, environment: String): String? =
    keystoreProperties.getProperty(property)?.takeIf { it.isNotBlank() }
        ?: System.getenv(environment)?.takeIf { it.isNotBlank() }

val releaseStorePath = signingValue("storeFile", "ORIGIN_KEYSTORE_PATH")
val releaseStorePassword = signingValue("storePassword", "ORIGIN_KEYSTORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "ORIGIN_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "ORIGIN_KEY_PASSWORD")
val hasReleaseSigning = releaseStorePath != null &&
    releaseStorePassword != null &&
    releaseKeyAlias != null &&
    releaseKeyPassword != null &&
    file(releaseStorePath).exists()

android {
    namespace = "io.originlabs.originagent"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "io.originlabs.originagent"
        minSdk = 26
        targetSdk = 37
        versionCode = 9
        versionName = "1.2.0"

        // The APK targets real phones. QVAC's preview runtime is arm64-only;
        // LiteRT-LM has no 32-bit build. Keeping armeabi-v7a here means an
        // Android 8 32-bit phone still installs and runs the MediaPipe path.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStorePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // A protected release keystore signs direct builds when configured.
            // Without one, the debug key keeps the build installable.
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        // QVAC ships ~120 MB of arm64 native code. Compressing it in the APK
        // keeps the download near 130 MB; the installer extracts it once.
        jniLibs {
            useLegacyPackaging = true
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/*.kotlin_module"
            excludes += "/META-INF/LICENSE*"
            excludes += "/META-INF/NOTICE*"
        }
    }

    lint {
        // Release lint runs its own analyzer that needs more heap than the
        // 4 GB-device build profile allows. Quality is gated by CI build and
        // unit tests; a dedicated lint job can be added separately.
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.appwrite.android)
    implementation(libs.pdfbox.android)
    implementation(libs.mediapipe.tasks.genai)
    implementation(libs.litertlm.android)
    // QVAC's preview runtime. It is loaded only on Android 9+ arm64; older
    // devices keep the MediaPipe/LiteRT-LM paths and never touch its classes.
    implementation(libs.qvac.sdk.android.llm)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    // Android's org.json stubs throw in JVM tests; the reference implementation
    // lets Ring 3 protocol and snapshot codecs be tested without a device.
    testImplementation(libs.org.json)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
