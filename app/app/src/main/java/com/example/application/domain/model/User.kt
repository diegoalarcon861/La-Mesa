package com.example.application.domain.model

data class User(
    val id: UserId,
    val name: String,
    val email: String,
    val bio: String,
    val avatar: String,
)

data class NewUser(
    val name: String,
    val email: String,
    val password: String,
    val bio: String,
    val avatar: String = PLACEHOLDER_IMAGE,
)
