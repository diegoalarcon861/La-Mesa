package com.example.application.domain.repository

import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeDraft
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.UserId
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    /** Recetas con su autor, de la más reciente a la más antigua. */
    fun observeRecipes(): Flow<List<RecipeWithAuthor>>

    suspend fun getById(id: RecipeId): Recipe?

    /** Guarda una receta nueva y devuelve su id. */
    suspend fun create(authorId: UserId, draft: RecipeDraft): RecipeId

    suspend fun update(recipe: Recipe)

    suspend fun delete(recipe: Recipe)

    /** Suma [delta] (1 al guardar, -1 al quitar) al número de personas que guardaron la receta. */
    suspend fun changeSaves(id: RecipeId, delta: Int)
}