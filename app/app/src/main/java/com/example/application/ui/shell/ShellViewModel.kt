package com.example.application.ui.shell

import androidx.lifecycle.ViewModel
import com.example.application.domain.repository.SessionRepository
import com.example.application.ui.navigation.AppNavigator

/** Conserva navegación y mensajes durante los cambios de configuración y los comparte con las demás pantallas. */
class ShellViewModel(sessionRepository: SessionRepository) : ViewModel() {
    val navigator = AppNavigator(sessionRepository.currentUserId)
    val messenger = Messenger()
}
