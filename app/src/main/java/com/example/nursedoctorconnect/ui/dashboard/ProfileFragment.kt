package com.example.nursedoctorconnect.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.State
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle

import com.example.nursedoctorconnect.MainActivity
import com.example.nursedoctorconnect.data.database.AppDatabase
import com.example.nursedoctorconnect.databinding.FragmentProfileBinding
import com.example.nursedoctorconnect.utils.PrefManager
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val prefManager by lazy { PrefManager(requireContext()) }
    private val database by lazy { AppDatabase.getDatabase(requireContext(), viewLifecycleOwner.lifecycleScope) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadUserProfile()
        setupLogoutButton()
    }

    private fun loadUserProfile() {
        val userId = prefManager.getUserId() ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            val user = database.userDao().getUserById(userId)

            user?.let {
                binding.tvName.text = it.name
                binding.tvEmail.text = it.email
                binding.tvSchool.text = it.school
                binding.tvPhone.text = it.phoneNumber
            }
        }
    }


    private fun setupLogoutButton() {
        binding.btnLogout.setOnClickListener {
            prefManager.clearSession()
            val intent = Intent(requireActivity(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}