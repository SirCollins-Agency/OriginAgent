package io.originlabs.originagent.core

/**
 * Appwrite Cloud configuration for Origin Agent.
 *
 * The endpoint and project ID are public client identifiers. Never place a
 * server API key in this module or anywhere else inside the application.
 */
object AppwriteConfig {
    const val ENDPOINT = "https://fra.cloud.appwrite.io/v1"
    const val PROJECT_ID = "6b1d1bf60017dd0ef7d7"
    const val PROJECT_NAME = "OriginAgent-Backend"
    const val APP_VERSION = "1.1.0"
}
