package com.mydv.bsitest.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.mydv.bsitest.databinding.FragmentDashboardBinding
import com.mydv.bsitest.ui.home.HomeContract
import com.mydv.bsitest.ui.home.HomeUiState
import com.mydv.bsitest.ui.posts.PostsAdapter

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private var adapter: PostsAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val actions = requireActivity() as HomeContract.Actions
        adapter = PostsAdapter(actions::toggleBookmark)
        binding.postsList.layoutManager = LinearLayoutManager(requireContext())
        binding.postsList.adapter = adapter
        binding.postsRefresh.setOnRefreshListener { actions.refreshPosts() }
        binding.retryButton.setOnClickListener { actions.refreshPosts() }
        render(actions.currentState())
    }

    fun render(state: HomeUiState) {
        val currentAdapter = adapter ?: return
        binding.postsRefresh.isRefreshing = state.isLoading
        binding.loadingMessage.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        binding.errorPanel.visibility = if (state.hasError) View.VISIBLE else View.GONE
        binding.postsList.visibility = if (state.hasError) View.GONE else View.VISIBLE

        val bookmarkedIds = state.bookmarkedPosts.mapTo(mutableSetOf()) { it.id }
        currentAdapter.addDataPosts(state.posts, bookmarkedIds, state.bookmarksLoaded)
    }

    override fun onDestroyView() {
        adapter = null
        _binding = null
        super.onDestroyView()
    }
}
