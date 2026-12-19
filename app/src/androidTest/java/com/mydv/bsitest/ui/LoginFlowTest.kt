package com.mydv.bsitest.ui

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.platform.app.InstrumentationRegistry
import com.mydv.bsitest.R
import com.mydv.bsitest.data.preferences.SessionStore
import com.mydv.bsitest.ui.login.LoginActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.hamcrest.Matchers.containsString
import org.junit.After
import org.junit.Before
import org.junit.Test

class LoginFlowTest {
    private lateinit var sessionStore: SessionStore

    @Before
    fun clearSession() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        sessionStore = SessionStore(context)
        sessionStore.clear()
    }

    @After
    fun cleanUpSession() {
        sessionStore.clear()
    }

    @Test
    fun emptyFieldsShowValidationMessage() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            onView(withId(R.id.loginButton)).perform(click())
            onView(withText(containsString("Username dan password wajib diisi")))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun submittingLoginFormPersistsSession() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            onView(withId(R.id.usernameInput)).perform(replaceText("maul"))
            onView(withId(R.id.passwordInput)).perform(replaceText("password"))
            onView(withId(R.id.loginButton)).perform(click())

            assertTrue(sessionStore.isLoggedIn)
            assertEquals("maul", sessionStore.username)
        }
    }
}
