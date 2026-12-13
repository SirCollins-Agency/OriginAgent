package io.originlabs.originagent.core

import android.content.Context
import io.appwrite.ID
import io.appwrite.services.Account
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Membership identity through the Appwrite Android SDK.
 *
 * Guest Mode requires no network: the app is fully usable with local data and
 * identity [AccessMode.GUEST]. An existing session is checked opportunistically
 * on startup; if that check fails, the app simply stays in Guest Mode. Signing
 * in upgrades the same local store to a membership identity; it never gates
 * local content behind the cloud.
 */
class IdentityRepository(context: Context) {

    private val account = Account(Appwrite.client(context))

    suspend fun current(): Identity? = withContext(Dispatchers.IO) {
        runCatching { account.get() }.getOrNull()?.let { user ->
            Identity(
                mode = AccessMode.MEMBER,
                userId = user.id,
                email = user.email,
                name = user.name,
            )
        }
    }

    suspend fun signIn(email: String, password: String): Identity = withContext(Dispatchers.IO) {
        account.createEmailPasswordSession(email, password)
        account.get().let { user ->
            Identity(AccessMode.MEMBER, user.id, user.email, user.name)
        }
    }

    suspend fun signUp(name: String, email: String, password: String): Identity =
        withContext(Dispatchers.IO) {
            account.create(ID.unique(), email, password, name)
            account.get().let { user ->
                Identity(AccessMode.MEMBER, user.id, user.email, user.name)
            }
        }

    suspend fun signOut() = withContext(Dispatchers.IO) {
        try {
            account.deleteSession("current")
        } catch (_: Exception) {
            // Already signed out or offline: local data is unaffected.
        }
        Unit
    }
}
