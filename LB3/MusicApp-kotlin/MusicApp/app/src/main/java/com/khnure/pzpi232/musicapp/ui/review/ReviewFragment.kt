package com.khnure.pzpi232.musicapp.ui.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.khnure.pzpi232.musicapp.MusicApplication
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.data.remote.models.ReviewDto
import com.khnure.pzpi232.musicapp.databinding.FragmentReviewBinding
import com.khnure.pzpi232.musicapp.databinding.ItemReviewBinding
import com.khnure.pzpi232.musicapp.ui.ViewModelFactory
import com.khnure.pzpi232.musicapp.utils.Resource

class ReviewFragment : Fragment(R.layout.fragment_review) {
    private var _b: FragmentReviewBinding? = null
    private val b get() = _b!!
    private val args: ReviewFragmentArgs by navArgs()
    private val vm: ReviewViewModel by viewModels {
        ViewModelFactory((requireActivity().application as MusicApplication).repository)
    }
    private val session get() = (requireActivity().application as MusicApplication).session

    private val adapter = ReviewAdapter(
        onDelete = { review -> vm.deleteReview(review.id, args.trackId) },
        currentUserId = { session.userId ?: "" }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentReviewBinding.bind(view)
        b.rvReviews.adapter = adapter
        b.tvTrackTitle.text = args.trackTitle

        vm.loadReviews(args.trackId)

        vm.reviews.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Success -> {
                    adapter.submitList(state.data)
                    val avg = if (state.data.isEmpty()) null
                    else state.data.map { it.rating }.average()
                    b.tvAvgRating.text = avg?.let { "Рейтинг: %.1f ⭐ (${state.data.size})".format(it) } ?: ""
                }
                is Resource.Error -> toast(state.message)
                else -> {}
            }
        }

        vm.addState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Success -> { toast("Відгук додано!"); b.etReviewText.setText("") }
                is Resource.Error   -> toast(state.message)
                else -> {}
            }
        }

        b.btnSubmit.setOnClickListener {
            val text   = b.etReviewText.text.toString().trim()
            val rating = b.ratingBar.rating.toInt()
            if (text.isEmpty()) { toast("Введіть текст відгуку"); return@setOnClickListener }
            if (rating == 0) { toast("Оберіть рейтинг"); return@setOnClickListener }
            vm.addReview(args.trackId, text, rating)
        }
    }

    private fun toast(msg: String) = Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    override fun onDestroyView() { super.onDestroyView(); _b = null }
}

class ReviewAdapter(
    private val onDelete: (ReviewDto) -> Unit,
    private val currentUserId: () -> String
) : ListAdapter<ReviewDto, ReviewAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemReviewBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(r: ReviewDto) {
            binding.tvUsername.text = r.username
            binding.tvText.text = r.text
            binding.tvRating.text = "⭐".repeat(r.rating)
            binding.tvDate.text = r.createdAt.take(10)
            val isOwn = r.userId == currentUserId()
            binding.btnDelete.visibility = if (isOwn) View.VISIBLE else View.GONE
            binding.btnDelete.setOnClickListener { onDelete(r) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<ReviewDto>() {
            override fun areItemsTheSame(a: ReviewDto, b: ReviewDto) = a.id == b.id
            override fun areContentsTheSame(a: ReviewDto, b: ReviewDto) = a == b
        }
    }
}
