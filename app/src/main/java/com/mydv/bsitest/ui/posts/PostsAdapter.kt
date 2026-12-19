package com.mydv.bsitest.ui.posts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mydv.bsitest.R
import com.mydv.bsitest.data.model.Post
import com.mydv.bsitest.databinding.ItemPostBinding

class PostsAdapter(
    private val onBookmarkClick: (Post) -> Unit,
) : RecyclerView.Adapter<PostsAdapter.PostViewHolder>() {

    private val posts = mutableListOf<Post>()
    private var bookmarkedPostIds: Set<Int> = emptySet()
    private var bookmarksLoaded = false

    fun addDataPosts(newPosts: List<Post>, bookmarkedIds: Set<Int>, areBookmarksLoaded: Boolean) {
        posts.clear()
        posts.addAll(newPosts)
        bookmarkedPostIds = bookmarkedIds
        bookmarksLoaded = areBookmarksLoaded
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    override fun getItemCount(): Int = posts.size

    override fun onViewRecycled(holder: PostViewHolder) {
        holder.clearImage()
        super.onViewRecycled(holder)
    }

    inner class PostViewHolder(private val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            binding.postNumber.text = binding.root.context.getString(R.string.post_number, post.id)
            binding.postTitle.text = post.title
            binding.postBody.text = post.body

            val isBookmarked = post.id in bookmarkedPostIds
            binding.postBookmark.isEnabled = bookmarksLoaded
            binding.postBookmark.setImageResource(
                if (isBookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_outline
            )
            binding.postBookmark.contentDescription = binding.root.context.getString(
                if (isBookmarked) R.string.hapus_bookmark else R.string.tambah_bookmark
            )
            binding.postBookmark.setOnClickListener { onBookmarkClick(post) }

            binding.postImage.contentDescription = binding.root.context.getString(
                R.string.post_image_description,
                post.title
            )
            Glide.with(binding.postImage)
                .load("https://picsum.photos/id/${post.id}/200/200")
                .placeholder(R.drawable.bg_post_image_placeholder)
                .error(R.drawable.bg_post_image_placeholder)
                .centerCrop()
                .into(binding.postImage)
        }

        fun clearImage() {
            Glide.with(binding.postImage).clear(binding.postImage)
        }
    }
}
