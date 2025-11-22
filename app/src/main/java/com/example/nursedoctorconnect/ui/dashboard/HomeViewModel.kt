package com.example.nursedoctorconnect.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nursedoctorconnect.data.database.AppDatabase
import com.example.nursedoctorconnect.data.database.entities.Message
import kotlinx.coroutines.flow.Flow

class HomeViewModel(private val database: AppDatabase, private val nurseId: Int) : ViewModel() {

    val latestMessage: Flow<Message?> = database.messageDao().getLatestMessageForNurse(nurseId)
}

class HomeViewModelFactory(private val database: AppDatabase, private val nurseId: Int) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(database, nurseId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}