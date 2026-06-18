package com.khnure.pzpi232.musicapp.ui.home

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.khnure.pzpi232.musicapp.MusicApplication
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.databinding.FragmentListenLaterBinding
import com.khnure.pzpi232.musicapp.ui.ViewModelFactory

class ListenLaterFragment : Fragment(R.layout.fragment_listen_later) {
    private var _b: FragmentListenLaterBinding? = null
    private val b get() = _b!!
    private val vm: HomeViewModel by viewModels {
        ViewModelFactory((requireActivity().application as MusicApplication).repository)
    }

    private val adapter = TrackAdapter(
        onPlay         = {},
        onListenLater  = { vm.toggleListenLater(it.id) },
        onReview       = {},
        onDownload     = {},
        onAddToPlaylist = {}
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentListenLaterBinding.bind(view)
        b.rvTracks.adapter = adapter
        vm.listenLaterTracks.observe(viewLifecycleOwner) {
            adapter.submitList(it)
            b.tvEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
