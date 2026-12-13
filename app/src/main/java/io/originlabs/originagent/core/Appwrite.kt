package io.originlabs.originagent.core

import android.content.Context
import io.appwrite.Client

/**
 * Single, lazily created Appwrite client for the process.
 *
 * The Appwrite Android SDK is a client SDK: it needs only the endpoint and
 * project ID. Server API keys must stay on the server, never in the app.
 */
object Appwrite {
    @Volatile
    private var client: Client? = null

    fun client(context: Context): Client =
        client ?: synchronized(this) {
            client ?: Client(context.applicationContext)
                .setEndpoint(AppwriteConfig.ENDPOINT)
                .setProject(AppwriteConfig.PROJECT_ID)
                .also { client = it }
        }
}
