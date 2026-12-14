package io.originlabs.originagent.core

import android.content.Context
import org.json.JSONObject

/**
 * The person's own description of how Origin should work with them.
 *
 * This is not inferred from behaviour and it is never uploaded. It is a small,
 * editable profile that is inserted into the system prompt of whichever model
 * answers, so a local model and an external endpoint receive the same stated
 * preferences. Clearing it restores the neutral default.
 */

enum class ResponseTone(val label: String, val instruction: String) {
    WARM("Warm", "Use a warm, human tone without being sentimental."),
    DIRECT("Direct", "Be direct and concrete. Lead with the answer."),
    PLAYFUL("Playful", "Keep a light, playful tone without undermining the facts."),
    FORMAL("Formal", "Use a calm, formal register."),
}

enum class ResponseLength(val label: String, val instruction: String) {
    BRIEF("Brief", "Keep answers to a few sentences unless asked for more."),
    STANDARD("Standard", "Answer thoroughly but without padding."),
    DETAILED("Detailed", "Give a fuller explanation with reasoning and examples."),
}

data class PersonalProfile(
    val displayName: String = "",
    val pronouns: String = "",
    val tone: ResponseTone = ResponseTone.WARM,
    val length: ResponseLength = ResponseLength.STANDARD,
    val about: String = "",
    val boundaries: String = "",
    val updatedAt: Long = 0L,
) {
    val isEmpty: Boolean
        get() = displayName.isBlank() && pronouns.isBlank() && about.isBlank() &&
            boundaries.isBlank() && tone == ResponseTone.WARM && length == ResponseLength.STANDARD

    fun toJson(): JSONObject = JSONObject()
        .put("displayName", displayName)
        .put("pronouns", pronouns)
        .put("tone", tone.name)
        .put("length", length.name)
        .put("about", about)
        .put("boundaries", boundaries)
        .put("updatedAt", updatedAt)

    /** The instruction block handed to a model. Empty when nothing is set. */
    fun systemBlock(): String {
        if (isEmpty) return ""
        val responseLength = length
        return buildString {
            append("How the person wants Origin to respond:")
            if (displayName.isNotBlank()) append(" Address them as ${displayName.trim()}.")
            if (pronouns.isNotBlank()) append(" Their pronouns are ${pronouns.trim()}.")
            append(" ${tone.instruction}")
            append(" ${responseLength.instruction}")
            if (about.isNotBlank()) {
                append("\nAbout them: ")
                append(about.trim().take(1200))
            }
            if (boundaries.isNotBlank()) {
                append("\nBoundaries to respect: ")
                append(boundaries.trim().take(800))
            }
        }
    }

    companion object {
        fun fromJson(json: JSONObject): PersonalProfile = PersonalProfile(
            displayName = json.optString("displayName"),
            pronouns = json.optString("pronouns"),
            tone = runCatching { ResponseTone.valueOf(json.optString("tone")) }
                .getOrDefault(ResponseTone.WARM),
            length = runCatching { ResponseLength.valueOf(json.optString("length")) }
                .getOrDefault(ResponseLength.STANDARD),
            about = json.optString("about"),
            boundaries = json.optString("boundaries"),
            updatedAt = json.optLong("updatedAt", 0L),
        )
    }
}

class PersonalisationRepository(context: Context) {

    private val prefs = context.getSharedPreferences("origin_personal", Context.MODE_PRIVATE)

    fun profile(): PersonalProfile = prefs.getString(KEY_PROFILE, null)
        ?.let { runCatching { PersonalProfile.fromJson(JSONObject(it)) }.getOrNull() }
        ?: PersonalProfile()

    fun save(profile: PersonalProfile): PersonalProfile {
        val stamped = profile.copy(updatedAt = System.currentTimeMillis())
        prefs.edit().putString(KEY_PROFILE, stamped.toJson().toString()).apply()
        return stamped
    }

    fun clear(): PersonalProfile {
        prefs.edit().remove(KEY_PROFILE).apply()
        return PersonalProfile()
    }

    companion object {
        private const val KEY_PROFILE = "profile"
    }
}
