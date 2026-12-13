package io.originlabs.originagent.core

import android.content.Context
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

/**
 * Local persistence for the Ring 3 ecosystem layer.
 *
 * Kept separate from [OriginStore] on purpose: identity and pairing metadata
 * are not user content, and they must survive a workspace restore. There is no
 * network here; a relay or directory service would sit behind this class.
 */
class EcosystemRepository(context: Context) {

    private val prefs = context.getSharedPreferences("origin_ecosystem", Context.MODE_PRIVATE)

    fun device(appVersion: String): DeviceIdentity {
        val id = prefs.getString(KEY_DEVICE_ID, null)
            ?: UUID.randomUUID().toString().also {
                prefs.edit().putString(KEY_DEVICE_ID, it).apply()
            }
        val name = prefs.getString(KEY_DEVICE_NAME, null) ?: defaultDeviceName()
        return DeviceIdentity(id = id, name = name, appVersion = appVersion)
    }

    fun renameDevice(name: String) {
        val clean = name.trim().take(48)
        if (clean.isNotEmpty()) prefs.edit().putString(KEY_DEVICE_NAME, clean).apply()
    }

    fun token(): PairingToken {
        val stored = prefs.getString(KEY_TOKEN, null)
            ?.let { runCatching { PairingToken.fromJson(JSONObject(it)) }.getOrNull() }
        if (stored != null && stored.isActive()) return stored
        return rotateToken()
    }

    fun rotateToken(): PairingToken {
        val token = PairingTokens.newToken()
        prefs.edit().putString(KEY_TOKEN, token.toJson().toString()).apply()
        return token
    }

    fun linkedDevices(): List<LinkedDevice> {
        val raw = prefs.getString(KEY_LINKED, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    array.optJSONObject(index)?.let { add(LinkedDevice.fromJson(it)) }
                }
            }.sortedByDescending { it.lastSeen }
        }.getOrDefault(emptyList())
    }

    /** Link (or refresh) a device discovered through a handoff package. */
    fun link(device: DeviceIdentity, now: Long = System.currentTimeMillis()): List<LinkedDevice> {
        val existing = linkedDevices()
        val merged = existing.filterNot { it.id == device.id } + LinkedDevice(
            id = device.id,
            name = device.name,
            platform = device.platform,
            linkedAt = existing.firstOrNull { it.id == device.id }?.linkedAt ?: now,
            lastSeen = now,
            transport = "handoff",
        )
        val capped = merged.sortedByDescending { it.lastSeen }.take(MAX_LINKED)
        saveLinked(capped)
        return capped
    }

    fun unlink(deviceId: String): List<LinkedDevice> {
        val remaining = linkedDevices().filterNot { it.id == deviceId }
        saveLinked(remaining)
        return remaining
    }

    fun totalHandoffs(): Int = prefs.getInt(KEY_HANDOFFS, 0)

    fun recordHandoff(): Int {
        val next = totalHandoffs() + 1
        prefs.edit().putInt(KEY_HANDOFFS, next).apply()
        return next
    }

    private fun saveLinked(devices: List<LinkedDevice>) {
        val array = JSONArray()
        devices.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_LINKED, array.toString()).apply()
    }

    private fun defaultDeviceName(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val model = Build.MODEL.orEmpty().trim()
        val combined = listOf(manufacturer, model)
            .filter { it.isNotEmpty() && !it.equals("unknown", ignoreCase = true) }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .joinToString(" ")
        return combined.ifBlank { "Origin Android device" }.take(48)
    }

    companion object {
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_DEVICE_NAME = "device_name"
        private const val KEY_TOKEN = "pairing_token"
        private const val KEY_LINKED = "linked_devices"
        private const val KEY_HANDOFFS = "handoffs"
        private const val MAX_LINKED = 12
    }
}
