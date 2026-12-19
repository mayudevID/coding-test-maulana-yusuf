package com.mydv.bsitest

import com.mydv.bsitest.data.preferences.SessionRepository

class FakeSessionRepository(initiallyLoggedIn: Boolean = false) : SessionRepository {
    override var isLoggedIn = initiallyLoggedIn
    override var username: String? = null
    override var lastInteractionAt = 0L

    override fun logIn(username: String) {
        this.username = username
        isLoggedIn = true
    }

    override fun recordInteraction(time: Long) {
        lastInteractionAt = time
    }

    override fun clear() {
        isLoggedIn = false
        username = null
        lastInteractionAt = 0L
    }
}
