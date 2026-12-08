package com.example.application.ui.screens.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.User
import com.example.application.ui.theme.AppTheme
import com.example.application.ui.theme.GalleryColors
import com.example.application.ui.theme.Poppins

/**
 * Galería tipo Pinterest ("Cocina algo nuevo"), fiel a Figma (node 208:305).
 *
 * Cada mosaico es la foto de una receta guardada en Room ([recipes]); las columnas se adaptan al ancho
 * de pantalla (2 en un móvil vertical, más en horizontal o tablet). Al tocar un mosaico se llama a
 * [onOpenRecipe] con el id y la posición del mosaico en pantalla, para que la ficha se expanda desde ahí.
 */
@Composable
fun GalleryScreen(
    recipes: List<RecipeWithAuthor>,
    onOpenRecipe: (RecipeId, Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }

    val categories = remember(recipes) { recipes.galleryCategories() }
    // Si la categoría elegida ya no existe (por ejemplo se borró su última receta), se muestra todo
    val activeCategory = selectedCategory?.takeIf { it in categories }
    val items = remember(recipes, activeCategory) { recipes.galleryItems(activeCategory) }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
        modifier = modifier
            .fillMaxSize()
            .background(GalleryColors.background),
        // El muro llega hasta abajo (Galería a sangre): deja libre la zona de la barra de navegación
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            bottom = 28.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        ),
        verticalItemSpacing = 8.dp,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header", span = StaggeredGridItemSpan.FullLine) {
            GalleryHeader(
                count = items.size,
                categories = categories,
                selected = activeCategory,
                onSelect = { selectedCategory = it }
            )
        }

        if (items.isEmpty()) {
            item(key = "empty", span = StaggeredGridItemSpan.FullLine) {
                Text(
                    text = "Todavía no hay platillos publicados.",
                    color = GalleryColors.title,
                    fontFamily = Poppins,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        }

        items(items, key = { it.recipe.id }) { item ->
            GalleryTile(item = item, onClick = { bounds -> onOpenRecipe(item.recipe.id, bounds) })
        }
    }
}

// ------------------------------------------------------------------------------------------------
// Preview (móvil vertical). Los datos son SOLO de ejemplo para el preview; la app usa los de Room.
// ------------------------------------------------------------------------------------------------

@Preview(name = "Galería – móvil vertical", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun GalleryPhonePreview() {
    val chefs = listOf(
        User(id = 1, name = "Valeria Chef", email = "valeria@demo.com", bio = "Recetas fáciles", avatar = "img_ex"),
        User(id = 2, name = "Martin Pan", email = "martin@demo.com", bio = "Panadería artesanal", avatar = "img_ex"),
        User(id = 3, name = "Sofia Dulce", email = "sofia@demo.com", bio = "Postres caseros", avatar = "img_ex"),
    )
    fun sample(id: Int, chef: Int, title: String, category: String, image: String, rating: Float, rated: Int) =
        RecipeWithAuthor(
            recipe = Recipe(
                id = id, authorId = chefs[chef].id, title = title, description = "Receta de ejemplo",
                category = category, image = image, rating = rating, ratingCount = rated, savesCount = id * 100,
            ),
            author = chefs[chef],
        )

    val recipes = listOf(
        sample(1, 2, "Tarta de limón", "Postres", "stock_tart", 4.3f, 187),
        sample(2, 0, "Ensalada tibia de quinoa", "Saludable", "stock_salad", 4.6f, 312),
        sample(3, 0, "Salmón al horno con verduras", "Cenas", "stock_salmon", 4.9f, 718),
        sample(4, 1, "Tacos de pollo crujiente", "Cenas", "stock_tacos", 4.7f, 633),
        sample(5, 0, "Pasta con pesto casero", "Almuerzo", "stock_pasta", 4.5f, 421),
        sample(6, 2, "Sopa cremosa de calabaza", "Sopas", "stock_soup", 4.2f, 96),
        sample(7, 1, "Pan de masa madre", "Panadería", "stock_bread", 4.8f, 540),
        sample(8, 2, "Bowl de frutas y yogurt", "Desayunos", "stock_bowl", 0f, 0),
    )
    AppTheme {
        GalleryScreen(recipes = recipes, onOpenRecipe = { _, _ -> })
    }
}