package com.example.application.ui.screens.recipe

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeDraft
import com.example.application.ui.components.PrimaryActionButton
import com.example.application.ui.components.RecipeImage
import com.example.application.ui.components.SecondaryActionButton
import com.example.application.ui.navigation.AppNavigator

/** Formulario compartido para publicar ([isEditing] = false) o actualizar una receta. */
@Composable
fun RecipeFormRoute(
    isEditing: Boolean,
    navigator: AppNavigator,
    recipesViewModel: RecipesViewModel,
) {
    val navigation by navigator.state.collectAsStateWithLifecycle()
    val recipe by recipesViewModel.selectedRecipe.collectAsStateWithLifecycle()

    RecipeFormScreen(
        title = if (isEditing) "Actualizar receta" else "Publicar receta",
        initial = recipe?.recipe,
        isEditing = isEditing,
        formSessionToken = navigation.recipeFormToken,
        onSubmit = if (isEditing) recipesViewModel::updateRecipe else recipesViewModel::createRecipe,
    )
}

@Composable
fun RecipeFormScreen(
    title: String,
    initial: Recipe?,
    isEditing: Boolean,
    formSessionToken: Int,
    onSubmit: (RecipeDraft) -> Unit,
) {
    var recipeTitle by rememberSaveable(formSessionToken) { mutableStateOf(initial?.title.orEmpty()) }
    var description by rememberSaveable(formSessionToken) { mutableStateOf(initial?.description.orEmpty()) }
    var category by rememberSaveable(formSessionToken) { mutableStateOf(initial?.category.orEmpty()) }
    var image by rememberSaveable(formSessionToken) { mutableStateOf(initial?.image.orEmpty()) }

    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // El proveedor no ofrece permiso persistente; la imagen seguirá visible mientras dure el acceso.
            }
            image = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(recipeTitle, { recipeTitle = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(category, { category = it }, label = { Text("Categoría") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SecondaryActionButton(
                onClick = { imagePicker.launch(arrayOf("image/*")) },
                text = "Elegir del dispositivo",
                modifier = Modifier.weight(1f)
            )
            SecondaryActionButton(onClick = { image = "" }, text = "Quitar imagen", modifier = Modifier.weight(1f))
        }
        if (image.isNotBlank()) {
            RecipeImage(
                image = image,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
        PrimaryActionButton(
            onClick = { onSubmit(RecipeDraft(recipeTitle, description, category, image)) },
            enabled = recipeTitle.isNotBlank() && description.isNotBlank(),
            text = if (isEditing) "Actualizar" else "Publicar"
        )
    }
}
