package com.example.nursedoctorconnect.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.nursedoctorconnect.R
import com.example.nursedoctorconnect.data.database.AppDatabase
import com.example.nursedoctorconnect.databinding.FragmentHomeBinding
import com.example.nursedoctorconnect.utils.PrefManager
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch
import com.example.nursedoctorconnect.ui.dashboard.HomeViewModel
import com.example.nursedoctorconnect.ui.dashboard.HomeViewModelFactory
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val prefManager by lazy { PrefManager(requireContext()) }
    private val database by lazy { AppDatabase.getDatabase(requireContext(), viewLifecycleOwner.lifecycleScope) }


    private val nurseId by lazy { prefManager.getUserId() ?: -1 }


    private val homeViewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(database, nurseId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardConsultDoctor.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_doctorsFragment)
        }
        binding.cardFindHospital.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_mapFragment)
        }
        loadNurseProfile()
        observeLatestMessage()
    }

    private fun observeLatestMessage() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.latestMessage.collect { message ->
                    if (message == null) {
                        binding.tvRecentActivityPlaceholder.text = getString(R.string.no_recent_consultations)
                    } else {
                        val recentText = "Last chat with Dr. ${message.receiverId}: ${message.content.take(50)}..."
                        binding.tvRecentActivityPlaceholder.text = recentText
                    }
                }


            }

        }
    }
    private fun loadNurseProfile() {
        val nurseId = prefManager.getUserId() ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            val nurse = database.userDao().getUserById(nurseId)
            nurse?.let {
                binding.tvNurseName.text = it.name
                binding.tvNurseSchool.text=it.school
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}