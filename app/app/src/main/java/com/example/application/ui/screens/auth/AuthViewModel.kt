package com.example.application.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.domain.model.NewUser
import com.example.application.domain.repository.AppBootstrap
import com.example.application.domain.repository.SessionRepository
import com.example.application.domain.repository.UserRepository
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.shell.Messenger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AuthViewModel(
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository,
    private val bootstrap: AppBootstrap,
    private val navigator: AppNavigator,
    private val messenger: Messenger,
) : ViewModel() {

    init {
        viewModelScope.launch { restoreSession() }
    }

    private suspend fun restoreSession() {
        try {
            bootstrap.awaitReady()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            messenger.show("Error inicializando datos: ${error.message ?: "desconocido"}")
            return
        }

        val savedUserId = sessionRepository.currentUserId.value ?: return
        val user = userRepository.getById(savedUserId)
        if (user == null) {
            sessionRepository.signOut()
        } else {
            navigator.onSessionRestored(user.id)
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            if (email.isBlank() || password.isBlank()) {
                messenger.show("Completa correo y contrasena")
                return@launch
            }

            val user = userRepository.authenticate(email, password)
            if (user == null) {
                messenger.show("Credenciales incorrectas")
                return@launch
            }

            sessionRepository.signIn(user.id)
            navigator.onSignedIn(user.id)
        }
    }

    fun register(newUser: NewUser) {
        viewModelScope.launch {
            if (userRepository.emailExists(newUser.email)) {
                messenger.show("Este correo ya existe")
                return@launch
            }

            val created = userRepository.register(newUser)
            sessionRepository.signIn(created.id)
            navigator.onSignedIn(created.id)
        }
    }

    fun recoverPassword(email: String) {
        messenger.show(
            if (email.isBlank()) "Ingresa un correo" else "Si el correo existe, te enviamos instrucciones"
        )
        navigator.onPasswordRecoveryRequested()
    }

    fun logout() {
        sessionRepository.signOut()
        navigator.onSignedOut()
    }
}
