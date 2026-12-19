package com.mydv.bsitest.ui

import com.mydv.bsitest.FakeSessionRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class MainPresenterTest {
    @Test
    fun loggedInSessionOpensHome() {
        val view = FakeMainView()

        MainPresenter(view, FakeSessionRepository(initiallyLoggedIn = true)).start()

        assertEquals(1, view.homeOpenedCount)
        assertEquals(0, view.loginOpenedCount)
    }

    @Test
    fun loggedOutSessionOpensLogin() {
        val view = FakeMainView()

        MainPresenter(view, FakeSessionRepository()).start()

        assertEquals(0, view.homeOpenedCount)
        assertEquals(1, view.loginOpenedCount)
    }

    private class FakeMainView : MainPresenter.View {
        var homeOpenedCount = 0
        var loginOpenedCount = 0

        override fun openHome() {
            homeOpenedCount++
        }

        override fun openLogin() {
            loginOpenedCount++
        }
    }
}
