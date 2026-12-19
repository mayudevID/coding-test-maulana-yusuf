package com.mydv.bsitest.ui.home

import com.mydv.bsitest.data.model.Post

interface HomeContract {
    interface View {
        fun showGreeting(username: String?)
        fun render(state: HomeUiState)
        fun openLogin(sessionExpired: Boolean)
    }

    interface Actions {
        fun currentState(): HomeUiState
        fun refreshPosts()
        fun toggleBookmark(post: Post)
    }
}
