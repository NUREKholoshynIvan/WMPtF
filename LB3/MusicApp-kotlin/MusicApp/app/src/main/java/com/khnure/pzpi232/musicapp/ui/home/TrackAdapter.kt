package com.khnure.pzpi232.musicapp.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.data.local.entities.TrackEntity
import com.khnure.pzpi232.musicapp.databinding.ItemTrackBinding

class TrackAdapter(
    private val onPlay: (TrackEntity) -> Unit,
    private val onListenLater: (TrackEntity) -> Unit,
    private val onReview: (TrackEntity) -> Unit,
    private val onDownload: (TrackEntity) -> Unit,
    private val onAddToPlaylist: (TrackEntity) -> Unit
) : ListAdapter<TrackEntity, TrackAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(track: TrackEntity) {
            binding.apply {
                tvTitle.text  = track.title
                tvArtist.text = track.artist
                tvGenre.text  = track.genre
                tvPlays.text  = "▶ ${track.plays}"
                tvAlbum.text  = track.album ?: ""

                Glide.with(root).load(track.coverUrl)
                    .placeholder(R.drawable.ic_music_note)
                    .into(ivCover)

                btnPlay.setOnClickListener { onPlay(track) }
                btnListenLater.setOnClickListener { onListenLater(track) }
                btnReview.setOnClickListener { onReview(track) }
                btnDownload.setOnClickListener { onDownload(track) }
                btnAddPlaylist.setOnClickListener { onAddToPlaylist(track) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<TrackEntity>() {
            override fun areItemsTheSame(a: TrackEntity, b: TrackEntity) = a.id == b.id
            override fun areContentsTheSame(a: TrackEntity, b: TrackEntity) = a == b
        }
    }
}
