package com.example.application.ui.screens.recipe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.ui.components.CenteredMessage
import com.example.application.ui.components.PrimaryActionButton
import com.example.application.ui.components.RecipeImage
import com.example.application.ui.components.SecondaryActionButton
import com.example.application.ui.navigation.AppNavigator

@Composable
fun RecipeDetailRoute(
    navigator: AppNavigator,
    recipesViewModel: RecipesViewModel,
) {
    val recipe by recipesViewModel.selectedRecipe.collectAsStateWithLifecycle()
    val savedRecipeIds by recipesViewModel.savedRecipeIds.collectAsStateWithLifecycle()
    val currentUserId by recipesViewModel.currentUserId.collectAsStateWithLifecycle()

    RecipeDetailScreen(
        recipe = recipe,
        isSaved = recipe?.recipe?.id?.let { it in savedRecipeIds } == true,
        isAuthor = recipe?.author?.id == currentUserId,
        onToggleSaved = { recipe?.recipe?.id?.let(recipesViewModel::toggleSaved) },
        onOpenAuthor = { recipe?.author?.id?.let(navigator::openUserProfile) },
        onEdit = { recipe?.recipe?.id?.let(navigator::goEditRecipe) },
        onDelete = recipesViewModel::deleteSelectedRecipe,
    )
}

@Composable
fun RecipeDetailScreen(
    recipe: RecipeWithAuthor?,
    isSaved: Boolean,
    isAuthor: Boolean,
    onToggleSaved: () -> Unit,
    onOpenAuthor: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    if (recipe == null) {
        CenteredMessage("Receta no encontrada")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        RecipeImage(
            image = recipe.recipe.image,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(recipe.recipe.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Categoria: ${recipe.recipe.category}", color = MaterialTheme.colorScheme.primary)
            Text(recipe.recipe.description)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onOpenAuthor, modifier = Modifier.weight(1f)) { Text("Ver autor") }
                SecondaryActionButton(
                    onClick = onToggleSaved,
                    text = if (isSaved) "Guardada" else "Guardar",
                    modifier = Modifier.weight(1f)
                )
            }
            if (isAuthor) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryActionButton(onClick = onEdit, text = "Editar", modifier = Modifier.weight(1f))
                    SecondaryActionButton(onClick = onDelete, text = "Eliminar", modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
