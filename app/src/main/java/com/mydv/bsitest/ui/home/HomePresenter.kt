package com.mydv.bsitest.ui.home

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.mydv.bsitest.data.local.AppDatabase
import com.mydv.bsitest.data.local.BookmarkEntity
import com.mydv.bsitest.data.model.Post
import com.mydv.bsitest.data.preferences.SessionStore
import com.mydv.bsitest.data.remote.PostsApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import kotlin.time.Duration.Companion.milliseconds

class HomePresenter(context: Context, view: HomeContract.View) {
    companion object {
        private const val TAG = "HomePresenter"
        private const val INACTIVITY_TIMEOUT_MS = 180_000L
    }

    private val session = SessionStore(context)
    private var view: HomeContract.View? = view
    private val bookmarkDao = AppDatabase.getInstance(context).bookmarkDao()
    private val databaseExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val presenterScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var state = HomeUiState()
    private var sessionExpired = false
    private var navigationStarted = false
    private var viewResumed = false
    private var postsJob: Job? = null
    private var inactivityTimeoutJob: Job? = null

    fun start() {
        view?.showGreeting(session.username?.trim())
        if (!session.isLoggedIn) {
            openLogin(sessionExpired = false)
            return
        }

        checkInactivityTimeout()
        if (!sessionExpired) {
            loadBookmarks()
            refreshPosts()
        }
    }

    fun currentState(): HomeUiState = state

    fun onUserInteraction() {
        if (sessionExpired || !session.isLoggedIn) return
        session.recordInteraction(System.currentTimeMillis())
        scheduleInactivityTimeout()
    }

    fun onResume() {
        viewResumed = true
        checkInactivityTimeout()
    }

    fun onPause() {
        viewResumed = false
    }

    fun checkInactivityTimeout() {
        if (navigationStarted) return
        if (sessionExpired) {
            openLogin(sessionExpired = true)
            return
        }
        if (!session.isLoggedIn) {
            openLogin(sessionExpired = false)
            return
        }

        val lastInteraction = session.lastInteractionAt
        if (lastInteraction == 0L) {
            onUserInteraction()
            return
        }

        val remainingTime = INACTIVITY_TIMEOUT_MS - (System.currentTimeMillis() - lastInteraction)
        Log.d(TAG, "Time (ms): $remainingTime")

        if (remainingTime <= 0L) {
            expireSession()
        } else {
            scheduleInactivityTimeout(remainingTime)
        }
    }

    fun logOut() {
        clearSession()
        openLogin(sessionExpired = false)
    }

    fun refreshPosts() {
        if (navigationStarted) return
        postsJob?.cancel()
        state = state.copy(isLoading = true, hasError = false)
        publish()

        postsJob = presenterScope.launch {
            try {
                val posts = PostsApi.instance.getPosts()
                if (posts.isEmpty()) {
                    state = state.copy(isLoading = false, hasError = state.posts.isEmpty())
                } else {
                    state = state.copy(posts = posts, isLoading = false, hasError = false)
                }
                publish()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e(TAG, "Failed to load posts", error)
                state = state.copy(isLoading = false, hasError = state.posts.isEmpty())
                publish()
            }
        }
    }

    fun toggleBookmark(post: Post) {
        if (!state.bookmarksLoaded || navigationStarted) return

        val shouldBookmark = state.bookmarkedPosts.none { it.id == post.id }
        val bookmarks = if (shouldBookmark) {
            state.bookmarkedPosts + post
        } else {
            state.bookmarkedPosts.filterNot { it.id == post.id }
        }
        state = state.copy(bookmarkedPosts = bookmarks)
        publish()

        databaseExecutor.execute {
            runCatching {
                if (shouldBookmark) {
                    bookmarkDao.save(BookmarkEntity(post.id, post.title, post.body))
                } else {
                    bookmarkDao.delete(post.id)
                }
            }.onFailure { Log.e(TAG, "Failed to save bookmark", it) }
        }
    }

    fun destroy() {
        view = null
        presenterScope.cancel()
        postsJob = null
        inactivityTimeoutJob?.cancel()
        databaseExecutor.shutdown()
    }

    private fun loadBookmarks() {
        databaseExecutor.execute {
            val bookmarks = runCatching {
                bookmarkDao.getAll().map { Post(it.id, it.title, it.body) }
            }
                .onFailure { Log.e(TAG, "Failed to load bookmarks", it) }
                .getOrDefault(emptyList())

            mainHandler.post {
                state = state.copy(bookmarkedPosts = bookmarks, bookmarksLoaded = true)
                publish()
            }
        }
    }

    private fun scheduleInactivityTimeout(delayMs: Long = INACTIVITY_TIMEOUT_MS) {
        inactivityTimeoutJob?.cancel()
        inactivityTimeoutJob = presenterScope.launch {
            delay(delayMs.milliseconds)
            inactivityTimeoutJob = null
            checkInactivityTimeout()
        }
    }

    private fun expireSession() {
        if (sessionExpired) return
        sessionExpired = true
        clearSession()
        if (viewResumed) openLogin(sessionExpired = true)
    }

    private fun clearSession() {
        sessionExpired = true
        inactivityTimeoutJob?.cancel()
        session.clear()
    }

    private fun openLogin(sessionExpired: Boolean) {
        if (navigationStarted) return
        navigationStarted = true
        postsJob?.cancel()
        view?.openLogin(sessionExpired)
    }

    private fun publish() {
        view?.render(state)
    }
}
