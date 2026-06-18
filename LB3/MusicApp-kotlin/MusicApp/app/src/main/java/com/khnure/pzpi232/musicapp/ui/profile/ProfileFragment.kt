package com.khnure.pzpi232.musicapp.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.khnure.pzpi232.musicapp.MusicApplication
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.databinding.FragmentProfileBinding
import com.khnure.pzpi232.musicapp.ui.ViewModelFactory
import com.khnure.pzpi232.musicapp.utils.Resource

class ProfileFragment : Fragment(R.layout.fragment_profile) {
    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!
    private val vm: ProfileViewModel by viewModels {
        ViewModelFactory((requireActivity().application as MusicApplication).repository)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentProfileBinding.bind(view)

        vm.profile.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Success -> {
                    b.etUsername.setText(state.data.username)
                    b.tvEmail.text = state.data.email
                    b.etBio.setText(state.data.bio ?: "")
                }
                is Resource.Error -> toast(state.message)
                else -> {}
            }
        }

        vm.updateState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Success -> toast("Профіль оновлено!")
                is Resource.Error   -> toast(state.message)
                else -> {}
            }
        }

        b.btnSave.setOnClickListener {
            val username = b.etUsername.text.toString().trim()
            val bio      = b.etBio.text.toString().trim()
            vm.updateProfile(username, bio)
        }

        b.btnLogout.setOnClickListener {
            vm.logout()
            findNavController().navigate(R.id.action_profile_to_login)
        }
    }

    private fun toast(msg: String) = Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
