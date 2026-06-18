package com.khnure.pzpi232.musicapp.ui.playlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.khnure.pzpi232.musicapp.MusicApplication
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.data.local.entities.PlaylistEntity
import com.khnure.pzpi232.musicapp.databinding.FragmentPlaylistBinding
import com.khnure.pzpi232.musicapp.databinding.ItemPlaylistBinding
import com.khnure.pzpi232.musicapp.ui.ViewModelFactory

class PlaylistFragment : Fragment(R.layout.fragment_playlist) {
    private var _b: FragmentPlaylistBinding? = null
    private val b get() = _b!!
    private val vm: PlaylistViewModel by viewModels {
        ViewModelFactory((requireActivity().application as MusicApplication).repository)
    }

    private val adapter = PlaylistAdapter(
        onDelete = { vm.deletePlaylist(it.id) }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentPlaylistBinding.bind(view)
        b.rvPlaylists.adapter = adapter

        vm.playlists.observe(viewLifecycleOwner) { adapter.submitList(it) }

        b.btnCreate.setOnClickListener {
            val name = b.etPlaylistName.text.toString().trim()
            if (name.isEmpty()) { toast("Введіть назву"); return@setOnClickListener }
            vm.createPlaylist(name)
            b.etPlaylistName.setText("")
        }
    }

    private fun toast(msg: String) = Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    override fun onDestroyView() { super.onDestroyView(); _b = null }
}

class PlaylistAdapter(
    private val onDelete: (PlaylistEntity) -> Unit
) : ListAdapter<PlaylistEntity, PlaylistAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemPlaylistBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(pl: PlaylistEntity) {
            binding.tvName.text = pl.name
            binding.tvCount.text = "${pl.trackIds.split(",").filter { it.isNotBlank() }.size} треків"
            binding.btnDelete.setOnClickListener { onDelete(pl) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPlaylistBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<PlaylistEntity>() {
            override fun areItemsTheSame(a: PlaylistEntity, b: PlaylistEntity) = a.id == b.id
            override fun areContentsTheSame(a: PlaylistEntity, b: PlaylistEntity) = a == b
        }
    }
}
