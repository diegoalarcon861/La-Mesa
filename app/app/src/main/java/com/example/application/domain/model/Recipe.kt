package com.example.application.domain.model

data class Recipe(
    val id: RecipeId,
    val authorId: UserId,
    val title: String,
    val description: String,
    val category: String,
    val image: String,
    /** Calificación promedio (0 a 5). */
    val rating: Float = 0f,
    /** Cuántas personas calificaron la receta. */
    val ratingCount: Int = 0,
    /** Cuántas personas guardaron la receta. */
    val savesCount: Int = 0,
)

data class RecipeWithAuthor(
    val recipe: Recipe,
    val author: User,
)