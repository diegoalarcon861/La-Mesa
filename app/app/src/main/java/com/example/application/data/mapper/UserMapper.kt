package com.example.application.data.mapper

import com.example.application.data.local.entity.UserEntity
import com.example.application.domain.model.NewUser
import com.example.application.domain.model.User

internal fun UserEntity.toDomain(): User = User(
    id = idUser,
    name = name,
    email = email,
    bio = descrip,
    avatar = image,
)

internal fun NewUser.toEntity(): UserEntity = UserEntity(
    name = name,
    email = email,
    password = password,
    descrip = bio,
    image = avatar,
)
