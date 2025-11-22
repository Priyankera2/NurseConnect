package com.example.nursedoctorconnect.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nursedoctorconnect.data.database.AppDatabase
import com.example.nursedoctorconnect.data.database.entities.User
import kotlinx.coroutines.launch

class LoginViewModel(private val database: AppDatabase) : ViewModel() {

    private val _loginResult = MutableLiveData<User?>()
    val loginResult: LiveData<User?> = _loginResult

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Email and Password cannot be empty."
            return
        }

        viewModelScope.launch {
            try {
                val user = database.userDao().login(email, password)
                if (user != null) {
                    _loginResult.value = user
                } else {
                    _errorMessage.value = "Invalid email or password."
                }
            } catch (e: Exception) {
                _errorMessage.value = "An error occurred: ${e.message}"
            }
        }
    }
}