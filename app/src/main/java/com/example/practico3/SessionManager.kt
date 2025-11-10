package com.example.practico3

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SessionManager {
    private val _currentUsername = MutableStateFlow<String?>(null)
    val currentUsername: StateFlow<String?> = _currentUsername.asStateFlow()
    fun login(username: String) {
        _currentUsername.value = username.trim()
    }
    fun logout() {
        _currentUsername.value = null
    }
}