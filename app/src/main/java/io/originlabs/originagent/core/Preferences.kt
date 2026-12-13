package io.originlabs.originagent.core

import android.content.Context

/**
 * Experience preferences: onboarding, coach marks and the floating agent
 * position. Kept separate from user content so resetting the tour never
 * touches a memory or a Space.
 */
class OriginPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("origin_experience", Context.MODE_PRIVATE)

    fun welcomeSeen(): Boolean = prefs.getBoolean(KEY_WELCOME, false)

    fun markWelcomeSeen() {
        prefs.edit().putBoolean(KEY_WELCOME, true).apply()
    }

    fun tourSeen(): Boolean = prefs.getBoolean(KEY_TOUR, false)

    fun markTourSeen() {
        prefs.edit().putBoolean(KEY_TOUR, true).apply()
    }

    fun resetExperience() {
        prefs.edit()
            .putBoolean(KEY_WELCOME, false)
            .putBoolean(KEY_TOUR, false)
            .apply()
    }

    /** Normalised orb position (0..1) so it survives rotation and resizing. */
    fun orbPosition(): Pair<Float, Float> = prefs.getFloat(KEY_ORB_X, -1f) to
        prefs.getFloat(KEY_ORB_Y, -1f)

    fun saveOrbPosition(x: Float, y: Float) {
        prefs.edit()
            .putFloat(KEY_ORB_X, x.coerceIn(0f, 1f))
            .putFloat(KEY_ORB_Y, y.coerceIn(0f, 1f))
            .apply()
    }

    private companion object {
        const val KEY_WELCOME = "welcome_seen_v2"
        const val KEY_TOUR = "tour_seen_v2"
        const val KEY_ORB_X = "orb_x"
        const val KEY_ORB_Y = "orb_y"
    }
}
