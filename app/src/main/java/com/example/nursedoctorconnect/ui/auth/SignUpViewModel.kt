package com.example.nursedoctorconnect.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nursedoctorconnect.data.database.AppDatabase
import com.example.nursedoctorconnect.data.database.entities.User
import kotlinx.coroutines.launch

class SignUpViewModel(private val database: AppDatabase) : ViewModel() {

    private val _signUpResult = MutableLiveData<Long>()
    val signUpResult: LiveData<Long> = _signUpResult

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun register(name: String, email: String, password: String, school: String, phone: String) {
        if (name.isBlank() || email.isBlank()|| password.isBlank() || school.isBlank() || phone.isBlank()) {
            _errorMessage.value = "All fields are required."
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _errorMessage.value = "Invalid email format."
            return
        }
        if (password.length < 6) {
            _errorMessage.value = "Password must be at least 6 characters long."
            return
        }
        if (phone.length < 10) {
            _errorMessage.value = "Invalid phone number."
            return
        }

        viewModelScope.launch {
            try {
                val newUser = User(
                    name = name,
                    email = email,
                    password = password,
                    school = school,
                    phoneNumber = phone
                )
                val userId = database.userDao().register(newUser)
                if (userId > -1) {
                    _signUpResult.value = userId
                } else {
                    _errorMessage.value = "Registration failed. Email might already be in use."
                }
            } catch (e: Exception) {
                _errorMessage.value = "An error occurred: ${e.message}"
            }
        }
    }
}