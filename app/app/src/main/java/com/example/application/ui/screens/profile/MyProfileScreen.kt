package com.example.application.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.application.ui.components.PrimaryActionButton
import com.example.application.ui.components.RecipeCard
import com.example.application.ui.components.SecondaryActionButton
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.screens.recipe.RecipesViewModel

@Composable
fun MyProfileRoute(
    navigator: AppNavigator,
    profileViewModel: ProfileViewModel,
    recipesViewModel: RecipesViewModel,
) {
    val user by profileViewModel.currentUser.collectAsStateWithLifecycle()
    val recipes by recipesViewModel.myRecipes.collectAsStateWithLifecycle()

    MyProfileScreen(
        user = user,
        recipes = recipes,
        onOpenRecipe = navigator::openRecipe,
        onUpdateProfile = profileViewModel::updateProfile,
        onGoCreateRecipe = navigator::goCreateRecipe,
    )
}

@Composable
fun MyProfileScreen(
    user: User?,
    recipes: List<RecipeWithAuthor>,
    onOpenRecipe: (RecipeId) -> Unit,
    onUpdateProfile: (name: String, bio: String) -> Unit,
    onGoCreateRecipe: () -> Unit,
) {
    if (user == null) {
        CenteredMessage("Usuario no encontrado")
        return
    }

    var editing by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable(user.id) { mutableStateOf(user.name) }
    var bio by rememberSaveable(user.id) { mutableStateOf(user.bio) }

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
                    Text(user.email, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (editing) {
                    OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(bio, { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PrimaryActionButton(
                            onClick = {
                                onUpdateProfile(name, bio)
                                editing = false
                            },
                            text = "Guardar",
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryActionButton(onClick = { editing = false }, text = "Cancelar", modifier = Modifier.weight(1f))
                    }
                } else {
                    Text(user.bio.ifBlank { "Sin bio" })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PrimaryActionButton(onClick = { editing = true }, text = "Editar perfil", modifier = Modifier.weight(1f))
                        SecondaryActionButton(onClick = onGoCreateRecipe, text = "Nueva receta", modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            Text("Mis recetas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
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
