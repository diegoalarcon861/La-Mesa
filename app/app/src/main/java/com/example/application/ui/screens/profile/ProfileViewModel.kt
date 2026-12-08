package com.example.application.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.domain.model.User
import com.example.application.domain.repository.SessionRepository
import com.example.application.domain.repository.UserRepository
import com.example.application.ui.common.toStateFlow
import com.example.application.ui.navigation.AppNavigator
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository,
    private val navigator: AppNavigator,
) : ViewModel() {

    private val users: StateFlow<List<User>> = userRepository.observeUsers()
        .toStateFlow(viewModelScope, emptyList())

    val currentUser: StateFlow<User?> =
        combine(users, sessionRepository.currentUserId) { all, userId ->
            all.firstOrNull { it.id == userId }
        }.toStateFlow(viewModelScope, null)

    val selectedUser: StateFlow<User?> =
        combine(users, navigator.state) { all, navigation ->
            navigation.selectedUserId?.let { id -> all.firstOrNull { it.id == id } }
        }.toStateFlow(viewModelScope, null)

    fun updateProfile(name: String, bio: String) {
        viewModelScope.launch {
            val userId = sessionRepository.currentUserId.value ?: return@launch
            val updated = userRepository.updateProfile(userId, name.trim(), bio.trim())
            if (updated) navigator.onProfileUpdated(userId)
        }
    }
}
