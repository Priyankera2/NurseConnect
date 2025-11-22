package com.example.nursedoctorconnect.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nursedoctorconnect.data.database.AppDatabase
import com.example.nursedoctorconnect.databinding.FragmentChatBinding
import com.example.nursedoctorconnect.utils.PrefManager
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    private val args: ChatFragmentArgs by navArgs()

    private val prefManager by lazy { PrefManager(requireContext()) }
    private val database by lazy { AppDatabase.getDatabase(requireContext(), viewLifecycleOwner.lifecycleScope) }

    private val nurseId by lazy { prefManager.getUserId() ?: -1 }

    private val chatViewModel: ChatViewModel by viewModels {
        ChatViewModelFactory(database, nurseId, args.doctorId)
    }

    private lateinit var messageAdapter: MessageAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSendButton()
        observeMessages()
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter()
        binding.recyclerViewMessages.adapter = messageAdapter
        binding.recyclerViewMessages.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
    }

    private fun setupSendButton() {
        binding.btnSend.setOnClickListener {
            val messageText = binding.etMessageInput.text.toString()
            chatViewModel.sendMessage(messageText)
            binding.etMessageInput.text?.clear()
        }
    }

    private fun observeMessages() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                chatViewModel.messages.collect { messages ->
                    messageAdapter.submitList(messages)
                    binding.recyclerViewMessages.scrollToPosition(messages.size - 1)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.etMessageInput.text?.clear()

        _binding = null
    }
}