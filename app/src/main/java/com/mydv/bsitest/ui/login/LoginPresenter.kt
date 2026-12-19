package com.mydv.bsitest.ui.login

import com.mydv.bsitest.data.preferences.SessionRepository

class LoginPresenter(
    private val view: LoginContract.View,
    private val sessionStore: SessionRepository
) {
    fun logIn(username: String, password: String) {
        val cleanUsername = username.trim()
        if (cleanUsername.isEmpty() || password.isEmpty()) {
            view.showValidationError()
            return
        }

        sessionStore.logIn(cleanUsername)
        view.openHome()
    }
}
