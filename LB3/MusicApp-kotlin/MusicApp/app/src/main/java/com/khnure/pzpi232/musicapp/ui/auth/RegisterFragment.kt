package com.khnure.pzpi232.musicapp.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.khnure.pzpi232.musicapp.MusicApplication
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.databinding.FragmentRegisterBinding
import com.khnure.pzpi232.musicapp.ui.ViewModelFactory
import com.khnure.pzpi232.musicapp.utils.Resource

class RegisterFragment : Fragment(R.layout.fragment_register) {
    private var _b: FragmentRegisterBinding? = null
    private val b get() = _b!!
    private val vm: AuthViewModel by viewModels {
        ViewModelFactory((requireActivity().application as MusicApplication).repository)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentRegisterBinding.bind(view)

        b.btnRegister.setOnClickListener {
            val name  = b.etUsername.text.toString().trim()
            val email = b.etEmail.text.toString().trim()
            val pass  = b.etPassword.text.toString()
            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) { toast("Заповніть всі поля"); return@setOnClickListener }
            vm.register(name, email, pass)
        }
        b.tvLogin.setOnClickListener { findNavController().navigateUp() }

        vm.authState.observe(viewLifecycleOwner) { state ->
            b.btnRegister.isEnabled = state !is Resource.Loading
            when (state) {
                is Resource.Success -> findNavController().navigate(R.id.action_register_to_home)
                is Resource.Error   -> toast(state.message)
                else -> {}
            }
        }
    }

    private fun toast(msg: String) = Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
