package com.mydv.bsitest.ui.login

import com.mydv.bsitest.FakeSessionRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginPresenterTest {
    @Test
    fun blankUsernameShowsValidationError() {
        val view = FakeLoginView()
        val session = FakeSessionRepository()

        LoginPresenter(view, session).logIn("   ", "password")

        assertTrue(view.validationErrorShown)
        assertFalse(view.homeOpened)
        assertEquals(null, session.username)
    }

    @Test
    fun blankPasswordShowsValidationError() {
        val view = FakeLoginView()
        val session = FakeSessionRepository()

        LoginPresenter(view, session).logIn("username", "")

        assertTrue(view.validationErrorShown)
        assertFalse(view.homeOpened)
        assertEquals(null, session.username)
    }

    @Test
    fun validCredentialsTrimUsernameAndOpenHome() {
        val view = FakeLoginView()
        val session = FakeSessionRepository()

        LoginPresenter(view, session).logIn("  maul  ", "password")

        assertEquals("maul", session.username)
        assertTrue(session.isLoggedIn)
        assertTrue(view.homeOpened)
        assertFalse(view.validationErrorShown)
    }

    private class FakeLoginView : LoginContract.View {
        var validationErrorShown = false
        var homeOpened = false

        override fun showValidationError() {
            validationErrorShown = true
        }

        override fun openHome() {
            homeOpened = true
        }
    }

}
