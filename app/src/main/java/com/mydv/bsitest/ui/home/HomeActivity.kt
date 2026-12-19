package com.mydv.bsitest.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mydv.bsitest.R
import com.mydv.bsitest.data.model.Post
import com.mydv.bsitest.databinding.ActivityHomeBinding
import com.mydv.bsitest.ui.bookmark.BookmarkFragment
import com.mydv.bsitest.ui.dashboard.DashboardFragment
import com.mydv.bsitest.ui.login.LoginActivity

class HomeActivity : AppCompatActivity(), HomeContract.View, HomeContract.Actions {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var presenter: HomePresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        presenter = HomePresenter(applicationContext, this)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.contentToggleButton.setOnClickListener { toggleHomeOrBookmarkFragment() }
        binding.logoutButton.setOnClickListener { presenter.logOut() }

        supportFragmentManager.addOnBackStackChangedListener { updateToolbar() }
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.homeContent, DashboardFragment())
                .commit()
        }
        updateToolbar()
        presenter.start()
    }

    override fun onResume() {
        super.onResume()
        presenter.onResume()
    }

    override fun onPause() {
        presenter.onPause()
        super.onPause()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        presenter.onUserInteraction()
    }

    override fun onDestroy() {
        presenter.destroy()
        super.onDestroy()
    }

    override fun showGreeting(username: String?) {
        binding.greetingText.text = if (username.isNullOrEmpty()) {
            getString(R.string.hello)
        } else {
            getString(R.string.hello_username, username)
        }
    }

    override fun render(state: HomeUiState) {
        when (val fragment = supportFragmentManager.findFragmentById(R.id.homeContent)) {
            is DashboardFragment -> fragment.render(state)
            is BookmarkFragment -> fragment.render(state)
        }
    }

    override fun openLogin(sessionExpired: Boolean) {
        startActivity(
            Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra(LoginActivity.EXTRA_SESSION_EXPIRED, sessionExpired)
            }
        )
        finish()
    }

    override fun currentState(): HomeUiState = presenter.currentState()

    override fun refreshPosts() = presenter.refreshPosts()

    override fun toggleBookmark(post: Post) = presenter.toggleBookmark(post)

    private fun toggleHomeOrBookmarkFragment() {
        if (supportFragmentManager.findFragmentById(R.id.homeContent) is BookmarkFragment) {
            supportFragmentManager.popBackStack()
        } else {
            supportFragmentManager.beginTransaction()
                .replace(R.id.homeContent, BookmarkFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun updateToolbar() {
        val showingBookmarks =
            supportFragmentManager.findFragmentById(R.id.homeContent) is BookmarkFragment
        binding.contentToggleButton.setImageResource(
            if (showingBookmarks) R.drawable.ic_dashboard else R.drawable.ic_bookmark_outline
        )
        binding.contentToggleButton.contentDescription = getString(
            if (showingBookmarks) R.string.tampilkan_artikel else R.string.buka_bookmark
        )
    }
}
