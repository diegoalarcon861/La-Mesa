package com.example.application.ui.screens.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.ui.components.CenteredMessage
import com.example.application.ui.components.RecipeCard
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.screens.recipe.RecipesViewModel

@Composable
fun SavedRoute(
    navigator: AppNavigator,
    recipesViewModel: RecipesViewModel,
) {
    val recipes by recipesViewModel.savedRecipes.collectAsStateWithLifecycle()

    SavedScreen(
        recipes = recipes,
        onOpenRecipe = navigator::openRecipe,
    )
}

@Composable
fun SavedScreen(
    recipes: List<RecipeWithAuthor>,
    onOpenRecipe: (RecipeId) -> Unit,
) {
    if (recipes.isEmpty()) {
        CenteredMessage("Aún no tienes recetas guardadas")
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(recipes, key = { it.recipe.id }) { item ->
            RecipeCard(
                recipe = item,
                saved = true,
                onOpen = { onOpenRecipe(item.recipe.id) },
                onSave = {}
            )
        }
    }
}
