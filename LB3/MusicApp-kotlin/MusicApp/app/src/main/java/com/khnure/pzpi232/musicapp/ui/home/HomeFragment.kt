package com.khnure.pzpi232.musicapp.ui.home

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.khnure.pzpi232.musicapp.MusicApplication
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.data.local.entities.TrackEntity
import com.khnure.pzpi232.musicapp.databinding.FragmentHomeBinding
import com.khnure.pzpi232.musicapp.ui.ViewModelFactory
import com.khnure.pzpi232.musicapp.ui.player.MusicService
import com.khnure.pzpi232.musicapp.ui.playlist.PlaylistViewModel
import com.khnure.pzpi232.musicapp.utils.Resource

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!

    private val vm: HomeViewModel by viewModels {
        ViewModelFactory((requireActivity().application as MusicApplication).repository)
    }
    private val playlistVm: PlaylistViewModel by viewModels {
        ViewModelFactory((requireActivity().application as MusicApplication).repository)
    }

    private var musicService: MusicService? = null
    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            musicService = (binder as MusicService.MusicBinder).getService()
        }
        override fun onServiceDisconnected(name: ComponentName) { musicService = null }
    }

    private val adapter = TrackAdapter(
        onPlay         = { playTrack(it) },
        onListenLater  = { vm.toggleListenLater(it.id) },
        onReview       = { navigateToReviews(it) },
        onDownload     = { downloadTrack(it) },
        onAddToPlaylist = { showAddToPlaylistDialog(it) }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentHomeBinding.bind(view)
        super.onViewCreated(view, savedInstanceState)

        b.rvTracks.adapter = adapter
        bindService()

        vm.localTracks.observe(viewLifecycleOwner) { adapter.submitList(it) }
        vm.genres.observe(viewLifecycleOwner) { setupGenreChips(it) }
        vm.fetchState.observe(viewLifecycleOwner) { state ->
            b.swipeRefresh.isRefreshing = state is Resource.Loading
            if (state is Resource.Error) toast(state.message)
        }

        b.etSearch.addTextChangedListener { vm.fetchTracks(search = it.toString()) }
        b.swipeRefresh.setOnRefreshListener { vm.fetchTracks() }
        b.btnListenLater.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_listenLater)
        }

        vm.listenLaterToggle.observe(viewLifecycleOwner) { added ->
            toast(if (added) "Додано до «Прослухати пізніше»" else "Видалено з «Прослухати пізніше»")
        }
    }

    private fun setupGenreChips(genres: List<String>) {
        val all = listOf("Всі") + genres
        val chipAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, all)
        chipAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        b.spinnerGenre.adapter = chipAdapter
        b.spinnerGenre.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) {
                val genre = if (pos == 0) null else all[pos]
                vm.fetchTracks(genre = genre)
            }
            override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
        }
    }

    private fun playTrack(track: TrackEntity) {
        musicService?.playTrack(track) ?: run {
            bindService()
            toast("Підключення до плеєра...")
        }
    }

    private fun navigateToReviews(track: TrackEntity) {
        val action = HomeFragmentDirections.actionHomeToReviews(track.id, track.title)
        findNavController().navigate(action)
    }

    private fun downloadTrack(track: TrackEntity) {
        val url = (requireActivity().application as MusicApplication).repository.getDownloadUrl(track.id)
        val request = android.app.DownloadManager.Request(android.net.Uri.parse(url))
            .setTitle(track.title)
            .setDescription(track.artist)
            .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_MUSIC, "${track.title}.mp3")
        val dm = requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
        dm.enqueue(request)
        toast("Завантаження розпочато...")
    }

    private fun showAddToPlaylistDialog(track: TrackEntity) {
        val playlists = playlistVm.playlists.value ?: emptyList()
        if (playlists.isEmpty()) { toast("Спочатку створіть плейлист"); return }
        val names = playlists.map { it.name }.toTypedArray()
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Додати до плейлиста")
            .setItems(names) { _, i ->
                playlistVm.addTrackToPlaylist(playlists[i].id, track.id)
                toast("Додано до «${playlists[i].name}»")
            }.show()
    }

    private fun bindService() {
        val intent = Intent(requireContext(), MusicService::class.java)
        requireContext().bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }

    private fun toast(msg: String) = Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    override fun onDestroyView() {
        super.onDestroyView()
        requireContext().unbindService(connection)
        _b = null
    }
}
