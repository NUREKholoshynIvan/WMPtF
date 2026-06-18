package com.khnure.pzpi232.socialdb.ui.posts

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.khnure.pzpi232.socialdb.R
import com.khnure.pzpi232.socialdb.SocialApp
import com.khnure.pzpi232.socialdb.data.relations.PostWithAuthor
import com.khnure.pzpi232.socialdb.databinding.FragmentPostsBinding

class PostsFragment : Fragment(R.layout.fragment_posts) {

    private var _b: FragmentPostsBinding? = null
    private val b get() = _b!!

    private val vm: PostsViewModel by viewModels {
        PostsViewModelFactory((requireActivity().application as SocialApp).repository)
    }

    private val adapter by lazy {
        PostsAdapter(
            onLike    = { vm.toggleLike(it) },
            onComment = { showCommentDialog(it) },
            onDelete  = { vm.deletePost(it.post) },
            currentUserId = vm.currentUserId
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentPostsBinding.bind(view)
        b.rvPosts.adapter = adapter

        vm.posts.observe(viewLifecycleOwner) { adapter.submitList(it) }
        vm.message.observe(viewLifecycleOwner) { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }

        // Пошук
        b.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextChange(q: String): Boolean { vm.setQuery(q); return true }
            override fun onQueryTextSubmit(q: String): Boolean { vm.setQuery(q); return true }
        })

        // Фільтр за тегом
        b.etFilterTag.setOnEditorActionListener { v, _, _ ->
            vm.setTag(v.text.toString()); true
        }

        // Фільтр за автором
        b.etFilterAuthor.setOnEditorActionListener { v, _, _ ->
            vm.setAuthor(v.text.toString()); true
        }

        b.btnClearFilter.setOnClickListener {
            vm.clearFilter()
            b.searchView.setQuery("", false)
            b.etFilterTag.setText("")
            b.etFilterAuthor.setText("")
        }

        // Новий пост
        b.fabNewPost.setOnClickListener { showNewPostDialog() }
    }

    private fun showNewPostDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_new_post, null)
        val etContent = dialogView.findViewById<TextInputEditText>(R.id.etContent)
        val etTags    = dialogView.findViewById<TextInputEditText>(R.id.etTags)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Новий пост")
            .setView(dialogView)
            .setPositiveButton("Опублікувати") { _, _ ->
                vm.createPost(
                    content = etContent.text.toString(),
                    tags    = etTags.text.toString()
                )
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun showCommentDialog(post: PostWithAuthor) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_comment, null)
        val etComment = dialogView.findViewById<TextInputEditText>(R.id.etComment)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Коментар до «${post.post.content.take(30)}…»")
            .setView(dialogView)
            .setPositiveButton("Надіслати") { _, _ ->
                vm.addComment(post.post.id, etComment.text.toString())
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
