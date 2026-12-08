package com.example.application.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val idUser: Int = 0,
    val name: String,
    val email: String,
    val password: String,
    val descrip: String,
    val image: String,
)
