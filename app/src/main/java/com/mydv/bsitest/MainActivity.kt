package com.mydv.bsitest

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mydv.bsitest.data.preferences.SessionStore
import com.mydv.bsitest.ui.MainPresenter
import com.mydv.bsitest.ui.home.HomeActivity
import com.mydv.bsitest.ui.login.LoginActivity

class MainActivity : AppCompatActivity(), MainPresenter.View {
    private lateinit var presenter: MainPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter = MainPresenter(this, SessionStore(this))
        presenter.start()
    }

    override fun openHome() = launch(HomeActivity::class.java)

    override fun openLogin() = launch(LoginActivity::class.java)

    private fun launch(activity: Class<*>) {
        startActivity(Intent(this, activity))
        finish()
    }
}
