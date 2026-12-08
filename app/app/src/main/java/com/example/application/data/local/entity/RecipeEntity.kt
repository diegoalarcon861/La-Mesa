package com.example.application.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val idPost: Int = 0,
    val idUser: Int,
    val title: String,
    val description: String,
    val category: String,
    val image: String,
    /** Calificación promedio (0 a 5). */
    @ColumnInfo(defaultValue = "0") val rating: Float = 0f,
    /** Cuántas personas calificaron la receta. */
    @ColumnInfo(defaultValue = "0") val ratingCount: Int = 0,
    /** Cuántas personas guardaron la receta. */
    @ColumnInfo(defaultValue = "0") val savesCount: Int = 0,
)