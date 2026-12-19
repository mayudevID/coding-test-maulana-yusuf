package com.mydv.bsitest.ui.bookmark

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.mydv.bsitest.R
import com.mydv.bsitest.databinding.FragmentBookmarkBinding
import com.mydv.bsitest.ui.home.HomeContract
import com.mydv.bsitest.ui.home.HomeUiState
import com.mydv.bsitest.ui.posts.PostsAdapter

class BookmarkFragment : Fragment() {
    private var _binding: FragmentBookmarkBinding? = null
    private val binding get() = _binding!!
    private var adapter: PostsAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookmarkBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val actions = requireActivity() as HomeContract.Actions
        adapter = PostsAdapter(actions::toggleBookmark)

        binding.bookmarksList.layoutManager = LinearLayoutManager(requireContext())
        binding.bookmarksList.adapter = adapter
        render(actions.currentState())
    }

    fun render(state: HomeUiState) {
        val currentAdapter = adapter ?: return
        val bookmarkedIds = state.bookmarkedPosts.mapTo(mutableSetOf()) { it.id }
        currentAdapter.addDataPosts(state.bookmarkedPosts, bookmarkedIds, state.bookmarksLoaded)

        val hasBookmarks = state.bookmarkedPosts.isNotEmpty()
        binding.bookmarksList.visibility = if (hasBookmarks) View.VISIBLE else View.GONE
        binding.emptyBookmarks.visibility = if (hasBookmarks) View.GONE else View.VISIBLE
        binding.emptyBookmarks.text = getString(
            if (state.bookmarksLoaded) R.string.bookmark_kosong else R.string.memuat_bookmark
        )
    }

    override fun onDestroyView() {
        adapter = null
        _binding = null
        super.onDestroyView()
    }
}
