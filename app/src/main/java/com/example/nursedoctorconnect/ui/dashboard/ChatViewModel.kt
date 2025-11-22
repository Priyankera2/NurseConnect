package com.example.nursedoctorconnect.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nursedoctorconnect.data.database.AppDatabase
import com.example.nursedoctorconnect.data.database.entities.Message
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.random.Random

class ChatViewModel(
    private val database: AppDatabase,
    private val nurseId: Int,
    private val doctorId: Int
) : ViewModel() {

    val messages: Flow<List<Message>> = database.messageDao().getMessagesForChat(nurseId, doctorId)

    fun sendMessage(content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            val nurseMessage = Message(
                senderId = nurseId,
                receiverId = doctorId,
                content = content,
                timestamp = System.currentTimeMillis(),
                isFromDoctor = false
            )
            database.messageDao().insertMessage(nurseMessage)

            delay(1500)

            val doctorReply = getDoctorReply(content)
            val doctorMessage = Message(
                senderId = doctorId,
                receiverId = nurseId,
                content = doctorReply,
                timestamp = System.currentTimeMillis(),
                isFromDoctor = true
            )
            database.messageDao().insertMessage(doctorMessage)
        }
    }



    private fun getDoctorReply(userMessage: String): String {

        val message = userMessage.lowercase()

        val replyMap = mapOf(
            "fever" to "A fever can be concerning. Please monitor the student's temperature and ensure they stay hydrated. If it goes above 102°F, please contact a guardian.",
            "headache" to "Headaches can be a symptom of many things, from stress to vision issues. Has the student been screened for vision problems? If it's severe or sudden, I recommend a more thorough check-up.",
            "medication"  to "Thank you for checking. It's crucial to know the student's current medications. Please list any recent changes or new prescriptions they are taking. This helps avoid adverse reactions.",
            "allergy" to "Allergies are serious. Can you tell me what the student is allergic to? If they are having trouble breathing or show signs of a severe reaction, please use an EpiPen if available and call emergency services immediately.",
            "injury" to "For injuries, please assess the situation first. Is the student conscious? Is there bleeding? Apply basic first aid and keep them calm. If it's more than a minor cut or bruise, a medical evaluation is necessary.",
            "rash" to "Rashes can be caused by many things, including viruses or allergic reactions. Is it itchy? Is it spreading? A clear photo can help me determine the next steps.",
            "stomach" to "Stomach pain can have many causes. Where is the pain located? Any other symptoms like nausea or diarrhea? This will help me understand the potential issue.",
            "asthma" to "For asthma, does the student have their inhaler? Are they having trouble speaking or using their neck muscles to breathe? If they are in distress, don't hesitate to call for help.",
            "vomit" to "Vomiting can lead to dehydration quickly. Please encourage small sips of water and monitor for signs of dizziness. If it continues, we should consider an IV.",
            "pain" to "I understand the student is in pain. Can you describe it for me? On a scale of 1-10, where is it located? What makes it better or worse?",
            "help" to "I'm here to help. Please describe the situation as calmly and clearly as you can. What is the most urgent issue right now?",
            "thank you" to "It's my duty",
            "hi" to "I'm here to help. Please describe the situation.",
            "Thanks" to "No Problem. I hope Student is feeling better now"
        )

        for ((keyword, reply) in replyMap) {
            if (message.contains(keyword)) {
                return reply
            }
        }

        return "I'm not sure I understand. Can you provide more details or describe the symptoms differently?"
    }
}

class ChatViewModelFactory(
    private val database: AppDatabase,
    private val nurseId: Int,
    private val doctorId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(database, nurseId, doctorId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}