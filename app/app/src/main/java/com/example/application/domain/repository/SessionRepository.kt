package com.example.application.domain.repository

import com.example.application.domain.model.UserId
import kotlinx.coroutines.flow.StateFlow

/** Sesión activa del usuario; persiste entre ejecuciones de la app. */
interface SessionRepository {
    val currentUserId: StateFlow<UserId?>

    fun signIn(userId: UserId)

    fun signOut()
}
