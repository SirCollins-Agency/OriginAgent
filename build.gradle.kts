// Root build file for Origin Agent.
// AGP 9 has built-in Kotlin support, so no kotlin-android plugin is applied.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
