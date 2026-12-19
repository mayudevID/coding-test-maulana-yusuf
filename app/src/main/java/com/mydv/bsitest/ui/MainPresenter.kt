package com.mydv.bsitest.ui

import com.mydv.bsitest.data.preferences.SessionRepository

class MainPresenter(
    private val view: View,
    private val sessionStore: SessionRepository
) {
    interface View {
        fun openHome()
        fun openLogin()
    }

    fun start() {
        if (sessionStore.isLoggedIn) view.openHome() else view.openLogin()
    }
}
