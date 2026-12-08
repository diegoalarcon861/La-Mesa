package com.example.application.domain.repository

import com.example.application.domain.model.NewUser
import com.example.application.domain.model.User
import com.example.application.domain.model.UserId
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeUsers(): Flow<List<User>>

    suspend fun getById(id: UserId): User?

    /** Devuelve el usuario si las credenciales son correctas, o `null` en caso contrario. */
    suspend fun authenticate(email: String, password: String): User?

    suspend fun emailExists(email: String): Boolean

    suspend fun register(newUser: NewUser): User

    /** Actualiza nombre y bio. Devuelve `false` si el usuario no existe. */
    suspend fun updateProfile(id: UserId, name: String, bio: String): Boolean
}
