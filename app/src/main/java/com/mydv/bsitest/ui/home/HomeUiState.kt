package com.mydv.bsitest.ui.home

import com.mydv.bsitest.data.model.Post

data class HomeUiState(
    val posts: List<Post> = emptyList(),
    val bookmarkedPosts: List<Post> = emptyList(),
    val bookmarksLoaded: Boolean = false,
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)
