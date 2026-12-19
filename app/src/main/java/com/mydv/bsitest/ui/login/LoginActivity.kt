package com.mydv.bsitest.ui.login

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar
import com.mydv.bsitest.data.preferences.SessionStore
import com.mydv.bsitest.databinding.ActivityLoginBinding
import com.mydv.bsitest.ui.home.HomeActivity

class LoginActivity : AppCompatActivity(), LoginContract.View {

    companion object {
        const val EXTRA_SESSION_EXPIRED = "session_expired"
    }

    private lateinit var binding: ActivityLoginBinding
    private lateinit var presenter: LoginPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        presenter = LoginPresenter(this, SessionStore(this))

        if (intent.getBooleanExtra(EXTRA_SESSION_EXPIRED, false)) {
            intent.removeExtra(EXTRA_SESSION_EXPIRED)
            binding.root.post {
                Snackbar.make(
                    binding.root,
                    "Sesi habis, silakan login kembali",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }

        val header = binding.loginHeader
        val originalHeaderHeight = header.layoutParams.height
        val originalHeaderPaddingTop = header.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)

            header.setPadding(
                header.paddingLeft,
                originalHeaderPaddingTop + statusBarTop,
                header.paddingRight,
                header.paddingBottom
            )
            header.layoutParams = header.layoutParams.apply {
                height = originalHeaderHeight + statusBarTop
            }

            insets
        }

        binding.loginButton.setOnClickListener {
            val username = binding.usernameInput.text.toString().trim()
            val password = binding.passwordInput.text.toString()
            presenter.logIn(username, password)
        }
    }

    override fun showValidationError() {
        Snackbar.make(
            binding.root,
            "Username dan password wajib diisi",
            Snackbar.LENGTH_SHORT
        ).show()
    }

    override fun openHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}
