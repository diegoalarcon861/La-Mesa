package com.example.application.data.repository

import com.example.application.data.local.dao.UserDao
import com.example.application.data.mapper.toDomain
import com.example.application.data.mapper.toEntity
import com.example.application.domain.model.NewUser
import com.example.application.domain.model.User
import com.example.application.domain.model.UserId
import com.example.application.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepositoryImpl(
    private val userDao: UserDao,
) : UserRepository {

    override fun observeUsers(): Flow<List<User>> =
        userDao.observeAll().map { users -> users.map { it.toDomain() } }

    override suspend fun getById(id: UserId): User? =
        userDao.findById(id)?.toDomain()

    override suspend fun authenticate(email: String, password: String): User? =
        userDao.findByEmail(email)
            ?.takeIf { it.password == password }
            ?.toDomain()

    override suspend fun emailExists(email: String): Boolean =
        userDao.findByEmail(email) != null

    override suspend fun register(newUser: NewUser): User {
        val id = userDao.insert(newUser.toEntity())
        return userDao.findById(id.toInt())?.toDomain()
            ?: error("No se pudo leer el usuario recién creado (id=$id)")
    }

    override suspend fun updateProfile(id: UserId, name: String, bio: String): Boolean {
        val current = userDao.findById(id) ?: return false
        userDao.update(current.copy(name = name, descrip = bio))
        return true
    }
}
