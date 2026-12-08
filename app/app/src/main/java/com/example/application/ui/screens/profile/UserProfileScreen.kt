package com.example.application.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.User
import com.example.application.ui.components.AuthorAvatar
import com.example.application.ui.components.CenteredMessage
import com.example.application.ui.components.RecipeCard
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.screens.recipe.RecipesViewModel

@Composable
fun UserProfileRoute(
    navigator: AppNavigator,
    profileViewModel: ProfileViewModel,
    recipesViewModel: RecipesViewModel,
) {
    val user by profileViewModel.selectedUser.collectAsStateWithLifecycle()
    val recipes by recipesViewModel.selectedUserRecipes.collectAsStateWithLifecycle()

    UserProfileScreen(
        user = user,
        recipes = recipes,
        onOpenRecipe = navigator::openRecipe,
    )
}

@Composable
fun UserProfileScreen(
    user: User?,
    recipes: List<RecipeWithAuthor>,
    onOpenRecipe: (RecipeId) -> Unit,
) {
    if (user == null) {
        CenteredMessage("Perfil no encontrado")
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AuthorAvatar(user.name)
                Column(modifier = Modifier.padding(start = 10.dp)) {
                    Text(user.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(user.bio)
                }
            }
        }
        items(recipes, key = { it.recipe.id }) { item ->
            RecipeCard(
                recipe = item,
                saved = false,
                onOpen = { onOpenRecipe(item.recipe.id) },
                onSave = {}
            )
        }
    }
}
