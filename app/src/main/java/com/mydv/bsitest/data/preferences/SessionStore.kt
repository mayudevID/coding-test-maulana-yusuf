package com.mydv.bsitest.data.preferences

import android.content.Context
import androidx.core.content.edit

interface SessionRepository {
    val isLoggedIn: Boolean
    val username: String?
    val lastInteractionAt: Long

    fun logIn(username: String)
    fun recordInteraction(time: Long)
    fun clear()
}

class SessionStore(context: Context) : SessionRepository {
    private val preferences = createEncryptedPreferences(context.applicationContext)

    override val isLoggedIn: Boolean
        get() = preferences.getBoolean(KEY_IS_LOGGED_IN, false)

    override val username: String?
        get() = preferences.getString(KEY_USERNAME, null)

    override val lastInteractionAt: Long
        get() = preferences.getLong(KEY_LAST_INTERACTION, 0L)

    override fun logIn(username: String) {
        preferences.edit {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USERNAME, username)
        }
    }

    override fun recordInteraction(time: Long) {
        preferences.edit { putLong(KEY_LAST_INTERACTION, time) }
    }

    override fun clear() {
        preferences.edit { clear() }
    }

    companion object {
        const val KEY_IS_LOGGED_IN = "is_logged_in"
        const val KEY_USERNAME = "username"
        const val KEY_LAST_INTERACTION = "last_interaction_at"
    }
}
