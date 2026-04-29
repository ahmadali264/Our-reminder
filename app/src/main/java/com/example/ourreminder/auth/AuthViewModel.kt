package com.example.ourreminder.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _signedIn = MutableStateFlow(repo.isSignedIn())
    val signedIn: StateFlow<Boolean> = _signedIn
    val currentUserKey: StateFlow<String?> = repo.currentUserKeyFlow

    fun signIn(email: String, password: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repo.signIn(email.trim(), password)
            if (ok) _signedIn.value = true
            callback(ok)
        }
    }

    fun signUp(email: String, password: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repo.signUp(email.trim(), password)
            if (ok) _signedIn.value = true
            callback(ok)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repo.signOut()
            _signedIn.value = false
        }
    }
}

