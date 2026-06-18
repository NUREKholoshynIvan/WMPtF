package com.khnure.pzpi232.socialdb.ui.posts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.khnure.pzpi232.socialdb.data.relations.PostWithAuthor
import com.khnure.pzpi232.socialdb.databinding.ItemPostBinding
import java.text.SimpleDateFormat
import java.util.*

class PostsAdapter(
    private val onLike: (Long) -> Unit,
    private val onComment: (PostWithAuthor) -> Unit,
    private val onDelete: (PostWithAuthor) -> Unit,
    private val currentUserId: Long
) : ListAdapter<PostWithAuthor, PostsAdapter.VH>(DIFF) {

    private val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    inner class VH(val b: ItemPostBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: PostWithAuthor) {
            b.tvAuthor.text  = item.author.fullName
            b.tvUsername.text = "@${item.author.username}"
            b.tvContent.text = item.post.content
            b.tvDate.text    = sdf.format(Date(item.post.createdAt))
            b.tvTags.text    = if (item.post.tags.isNotEmpty()) "#${item.post.tags.replace(",", " #")}" else ""

            b.btnLike.setOnClickListener { onLike(item.post.id) }
            b.btnComment.setOnClickListener { onComment(item) }
            b.btnDelete.visibility = if (item.post.authorId == currentUserId)
                android.view.View.VISIBLE else android.view.View.GONE
            b.btnDelete.setOnClickListener { onDelete(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, pos: Int) = holder.bind(getItem(pos))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<PostWithAuthor>() {
            override fun areItemsTheSame(a: PostWithAuthor, b: PostWithAuthor) = a.post.id == b.post.id
            override fun areContentsTheSame(a: PostWithAuthor, b: PostWithAuthor) = a == b
        }
    }
}
