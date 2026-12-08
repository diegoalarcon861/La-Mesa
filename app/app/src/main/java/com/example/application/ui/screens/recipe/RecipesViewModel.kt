package com.example.application.ui.screens.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.domain.model.RecipeDraft
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.UserId
import com.example.application.domain.model.updatedWith
import com.example.application.domain.repository.RecipeRepository
import com.example.application.domain.repository.SessionRepository
import com.example.application.ui.common.toStateFlow
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.shell.Messenger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val LIST_SYNC_TIMEOUT_MILLIS = 2_000L

class RecipesViewModel(
    private val recipeRepository: RecipeRepository,
    private val sessionRepository: SessionRepository,
    private val navigator: AppNavigator,
    private val messenger: Messenger,
) : ViewModel() {

    val recipes: StateFlow<List<RecipeWithAuthor>> = recipeRepository.observeRecipes()
        .toStateFlow(viewModelScope, emptyList())

    private val _savedRecipeIds = MutableStateFlow<Set<RecipeId>>(emptySet())
    val savedRecipeIds: StateFlow<Set<RecipeId>> = _savedRecipeIds.asStateFlow()

    val currentUserId: StateFlow<UserId?> = sessionRepository.currentUserId

    val savedRecipes: StateFlow<List<RecipeWithAuthor>> =
        combine(recipes, _savedRecipeIds) { all, savedIds ->
            all.filter { it.recipe.id in savedIds }
        }.toStateFlow(viewModelScope, emptyList())

    val selectedRecipe: StateFlow<RecipeWithAuthor?> =
        combine(recipes, navigator.state) { all, navigation ->
            navigation.selectedRecipeId?.let { id -> all.firstOrNull { it.recipe.id == id } }
        }.toStateFlow(viewModelScope, null)

    val myRecipes: StateFlow<List<RecipeWithAuthor>> =
        combine(recipes, sessionRepository.currentUserId) { all, userId ->
            all.filter { it.author.id == userId }
        }.toStateFlow(viewModelScope, emptyList())

    val selectedUserRecipes: StateFlow<List<RecipeWithAuthor>> =
        combine(recipes, navigator.state) { all, navigation ->
            all.filter { it.author.id == navigation.selectedUserId }
        }.toStateFlow(viewModelScope, emptyList())

    fun toggleSaved(recipeId: RecipeId) {
        val wasSaved = recipeId in _savedRecipeIds.value
        _savedRecipeIds.update { saved -> if (recipeId in saved) saved - recipeId else saved + recipeId }
        viewModelScope.launch { recipeRepository.changeSaves(recipeId, if (wasSaved) -1 else 1) }
    }

    fun createRecipe(draft: RecipeDraft) {
        viewModelScope.launch {
            val userId = sessionRepository.currentUserId.value
            if (userId == null) {
                messenger.show("Inicia sesion para publicar")
                return@launch
            }
            if (!draft.isPublishable) {
                messenger.show("Completa titulo y descripcion")
                return@launch
            }

            val recipeId = recipeRepository.create(userId, draft.normalizedForCreation())
            awaitInList { it.recipe.id == recipeId }
            navigator.openRecipe(recipeId)
        }
    }

    fun updateRecipe(draft: RecipeDraft) {
        viewModelScope.launch {
            val recipeId = navigator.state.value.selectedRecipeId ?: return@launch
            val current = recipeRepository.getById(recipeId) ?: return@launch

            val updated = current.updatedWith(draft)
            recipeRepository.update(updated)
            awaitInList { it.recipe == updated }
            navigator.openRecipe(recipeId)
        }
    }

    fun deleteSelectedRecipe() {
        viewModelScope.launch {
            val recipeId = navigator.state.value.selectedRecipeId ?: return@launch
            val recipe = recipeRepository.getById(recipeId) ?: return@launch
            if (recipe.authorId != sessionRepository.currentUserId.value) {
                messenger.show("Solo puedes eliminar tus recetas")
                return@launch
            }

            recipeRepository.delete(recipe)
            _savedRecipeIds.update { it - recipeId }
            navigator.onRecipeDeleted()
        }
    }

    /**
     * Espera a que la lista observada refleje un cambio recién guardado, para que la pantalla
     * de destino no muestre "no encontrada" ni datos viejos un instante.
     */
    private suspend fun awaitInList(predicate: (RecipeWithAuthor) -> Boolean) {
        withTimeoutOrNull(LIST_SYNC_TIMEOUT_MILLIS) {
            recipes.first { list -> list.any(predicate) }
        }
    }
}