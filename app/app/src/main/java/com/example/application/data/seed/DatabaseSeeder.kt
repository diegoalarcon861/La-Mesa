package com.example.application.data.seed

import com.example.application.data.local.dao.RecipeDao
import com.example.application.data.local.dao.UserDao

/** Carga los datos de demostración si la base está vacía y corrige imágenes y valores de versiones anteriores. */
class DatabaseSeeder(
    private val userDao: UserDao,
    private val recipeDao: RecipeDao,
) {
    suspend fun seedIfNeeded() {
        if (userDao.count() == 0) {
            userDao.insertAll(SeedData.users)
        }
        if (recipeDao.count() == 0) {
            recipeDao.insertAll(SeedData.recipesFor(userDao.getAll()))
        }
        normalizeSeedRecipeImages()
        fillMissingSeedStats()
    }

    /** Tras la migración 2 -> 3 las recetas de demostración tienen sus datos en 0; se completan una sola vez. */
    private suspend fun fillMissingSeedStats() {
        recipeDao.getAll().forEach { recipe ->
            val stats = SeedData.statsByTitle[recipe.title] ?: return@forEach
            val untouched = recipe.rating == 0f && recipe.ratingCount == 0 && recipe.savesCount == 0
            if (untouched) {
                recipeDao.update(
                    recipe.copy(rating = stats.rating, ratingCount = stats.ratingCount, savesCount = stats.savesCount)
                )
            }
        }
    }

    private suspend fun normalizeSeedRecipeImages() {
        recipeDao.getAll().forEach { recipe ->
            val desired = SeedData.imageByTitle[recipe.title] ?: return@forEach
            if (recipe.image != desired) {
                recipeDao.update(recipe.copy(image = desired))
            }
        }
    }
}