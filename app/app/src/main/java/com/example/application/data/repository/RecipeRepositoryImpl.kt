package com.example.application.data.repository

import com.example.application.data.local.dao.RecipeDao
import com.example.application.data.local.dao.UserDao
import com.example.application.data.mapper.toDomain
import com.example.application.data.mapper.toEntity
import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeDraft
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.UserId
import com.example.application.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class RecipeRepositoryImpl(
    private val recipeDao: RecipeDao,
    private val userDao: UserDao,
) : RecipeRepository {

    override fun observeRecipes(): Flow<List<RecipeWithAuthor>> =
        combine(userDao.observeAll(), recipeDao.observeAll()) { users, recipes ->
            val authorsById = users.associateBy { it.idUser }
            recipes.mapNotNull { recipe ->
                authorsById[recipe.idUser]?.let { author ->
                    RecipeWithAuthor(recipe = recipe.toDomain(), author = author.toDomain())
                }
            }
        }

    override suspend fun getById(id: RecipeId): Recipe? =
        recipeDao.findById(id)?.toDomain()

    override suspend fun create(authorId: UserId, draft: RecipeDraft): RecipeId =
        recipeDao.insert(draft.toEntity(authorId)).toInt()

    override suspend fun update(recipe: Recipe) {
        recipeDao.update(recipe.toEntity())
    }

    override suspend fun delete(recipe: Recipe) {
        recipeDao.delete(recipe.toEntity())
    }

    override suspend fun changeSaves(id: RecipeId, delta: Int) {
        recipeDao.changeSaves(id, delta)
    }
}