package com.example.application.ui.screens.discover

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.UserId
import com.example.application.ui.components.AuthorAvatar
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.screens.recipe.RecipesViewModel

@Composable
fun DiscoverRoute(
    navigator: AppNavigator,
    recipesViewModel: RecipesViewModel,
) {
    val recipes by recipesViewModel.recipes.collectAsStateWithLifecycle()

    DiscoverScreen(
        recipes = recipes,
        onOpenRecipe = navigator::openRecipe,
        onOpenUser = navigator::openUserProfile,
    )
}

@Composable
fun DiscoverScreen(
    recipes: List<RecipeWithAuthor>,
    onOpenRecipe: (RecipeId) -> Unit,
    onOpenUser: (UserId) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(recipes, query) { recipes.filterByQuery(query) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar recetas") },
            modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.recipe.id }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenRecipe(item.recipe.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AuthorAvatar(item.author.name)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        ) {
                            Text(item.recipe.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                item.recipe.category,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(onClick = { onOpenUser(item.author.id) }) {
                            Text("Perfil", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

/** Coincide por título, categoría o nombre del autor, sin distinguir mayúsculas. */
internal fun List<RecipeWithAuthor>.filterByQuery(query: String): List<RecipeWithAuthor> =
    if (query.isBlank()) {
        this
    } else {
        filter {
            it.recipe.title.contains(query, ignoreCase = true) ||
                it.recipe.category.contains(query, ignoreCase = true) ||
                it.author.name.contains(query, ignoreCase = true)
        }
    }
