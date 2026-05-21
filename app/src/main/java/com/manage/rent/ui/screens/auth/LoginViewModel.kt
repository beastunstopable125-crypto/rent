package com.manage.rent.ui.screens.auth

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _loginError = MutableSharedFlow<String>()
    val loginError = _loginError.asSharedFlow()

    private val _loginSuccess = MutableSharedFlow<Unit>()
    val loginSuccess = _loginSuccess.asSharedFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            viewModelScope.launch {
                _loginError.emit("Email and password cannot be empty")
            }
            return
        }

        _isLoading.value = true
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    viewModelScope.launch {
                        _loginSuccess.emit(Unit)
                    }
                } else {
                    viewModelScope.launch {
                        _loginError.emit(task.exception?.message ?: "Login failed")
                    }
                }
            }
    }

    fun signUp(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            viewModelScope.launch {
                _loginError.emit("Email and password cannot be empty")
            }
            return
        }

        _isLoading.value = true
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    viewModelScope.launch {
                        _loginSuccess.emit(Unit)
                    }
                } else {
                    viewModelScope.launch {
                        _loginError.emit(task.exception?.message ?: "Sign up failed")
                    }
                }
            }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            viewModelScope.launch {
                _loginError.emit("Please enter your email")
            }
            return
        }
        auth.sendPasswordResetEmail(email)
    }
}
