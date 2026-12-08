package com.example.application.ui.screens.gallery

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.User
import com.example.application.domain.model.UserId
import com.example.application.ui.components.AppIcons
import com.example.application.ui.components.AppSearchBar
import com.example.application.ui.theme.AppTheme
import com.example.application.ui.theme.GalleryColors
import com.example.application.ui.theme.Poppins

/**
 * Ficha de la receta abierta desde la galería (Figma 386:281): botón de regreso, buscador, la receta en
 * una tarjeta grande y, debajo, más recetas para seguir explorando. Tocar otra receta del muro la
 * abre aquí mismo.
 *
 * El fondo es el mismo de la galería para que se sienta la misma mesa.
 */
@Composable
internal fun RecipeShowcaseScreen(
    item: RecipeWithAuthor,
    recipes: List<RecipeWithAuthor>,
    savedRecipeIds: Set<RecipeId>,
    heroVisible: Boolean,
    onHeroBounds: (Rect) -> Unit,
    onBack: () -> Unit,
    onOpenMenu: () -> Unit,
    onSelectRecipe: (RecipeId) -> Unit,
    onOpenFullRecipe: (RecipeId) -> Unit,
    onOpenAuthor: (UserId) -> Unit,
    onToggleSaved: (RecipeId) -> Unit,
    modifier: Modifier = Modifier,
    gridState: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
) {
    var query by rememberSaveable { mutableStateOf("") }
    val more = remember(recipes, item.recipe.id, query) { recipes.moreFromFeed(item, query) }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
        state = gridState,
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
        item(key = "top", span = StaggeredGridItemSpan.FullLine) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 14.dp)
            ) {
                BackButton(onBack)
                Spacer(Modifier.height(12.dp))
                AppSearchBar(query, { query = it }, onLeadingClick = onOpenMenu)
                Spacer(Modifier.height(15.dp))
            }
        }

        item(key = "card", span = StaggeredGridItemSpan.FullLine) {
            // Al elegir otra receta del muro, la tarjeta cambia con un fundido (no al guardar o actualizar datos)
            AnimatedContent(
                targetState = item,
                contentKey = { it.recipe.id },
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(160)) },
                label = "showcaseCard"
            ) { current ->
                ShowcaseCard(
                    item = current,
                    saved = current.recipe.id in savedRecipeIds,
                    heroVisible = heroVisible,
                    onHeroBounds = onHeroBounds,
                    onOpenFullRecipe = { onOpenFullRecipe(current.recipe.id) },
                    onToggleSaved = { onToggleSaved(current.recipe.id) },
                    onOpenAuthor = { onOpenAuthor(current.author.id) },
                )
            }
        }

        item(key = "more_title", span = StaggeredGridItemSpan.FullLine) {
            Text(
                text = "Más para inspirarte",
                color = GalleryColors.cream.copy(alpha = 0.85f),
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 27.sp,
                letterSpacing = 0.2.sp,
                modifier = Modifier.padding(top = 30.dp, bottom = 14.dp)
            )
        }

        if (more.isEmpty()) {
            item(key = "more_empty", span = StaggeredGridItemSpan.FullLine) {
                Text(
                    text = if (query.isNotBlank()) "No encontramos recetas con esa búsqueda." else "Por ahora no hay más recetas.",
                    color = GalleryColors.title,
                    fontFamily = Poppins,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }

        items(more, key = { it.recipe.id }) { other ->
            GalleryTile(item = other, onClick = { onSelectRecipe(other.recipe.id) })
        }
    }
}

/** Círculo de la esquina superior izquierda del diseño, ahora con la flecha de regreso. */
@Composable
private fun BackButton(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(GalleryColors.backButton)
            .clickable(role = Role.Button, onClickLabel = "Volver a la galería", onClick = onBack),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = AppIcons.ArrowBack,
            contentDescription = "Volver",
            tint = GalleryColors.card,
            modifier = Modifier.size(26.dp)
        )
    }
}

// ------------------------------------------------------------------------------------------------
// Preview (móvil vertical). Los datos son SOLO de ejemplo para el preview; la app usa los de Room.
// ------------------------------------------------------------------------------------------------

@Preview(name = "Ficha de receta – móvil vertical", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun RecipeShowcasePhonePreview() {
    val chefs = listOf(
        User(id = 1, name = "Valeria Chef", email = "valeria@demo.com", bio = "Recetas fáciles", avatar = "img_ex"),
        User(id = 2, name = "Martin Pan", email = "martin@demo.com", bio = "Panadería artesanal", avatar = "img_ex"),
    )
    fun sample(id: Int, chef: Int, title: String, category: String, image: String, rating: Float, rated: Int, saves: Int) =
        RecipeWithAuthor(
            recipe = Recipe(
                id = id, authorId = chefs[chef].id, title = title,
                description = "Salmón jugoso con verduras de temporada y un toque de hierbas frescas. Listo en una sola charola.",
                category = category, image = image, rating = rating, ratingCount = rated, savesCount = saves,
            ),
            author = chefs[chef],
        )

    val recipes = listOf(
        sample(1, 1, "Pan de masa madre", "Panadería", "stock_bread", 4.8f, 540, 3210),
        sample(2, 0, "Salmón al horno con verduras y hierbas", "Cenas", "stock_salmon", 4.5f, 718, 5390),
        sample(3, 1, "Tacos de pollo crujiente", "Cenas", "stock_tacos", 4.7f, 633, 4120),
        sample(4, 0, "Pasta con pesto casero", "Almuerzo", "stock_pasta", 4.5f, 421, 2475),
        sample(5, 0, "Ensalada tibia de quinoa", "Saludable", "stock_salad", 4.6f, 312, 1840),
        sample(6, 1, "Tarta de limón", "Postres", "stock_tart", 0f, 0, 926),
    )
    AppTheme {
        RecipeShowcaseScreen(
            item = recipes[1],
            recipes = recipes,
            savedRecipeIds = emptySet(),
            heroVisible = true,
            onHeroBounds = {},
            onBack = {},
            onOpenMenu = {},
            onSelectRecipe = {},
            onOpenFullRecipe = {},
            onOpenAuthor = {},
            onToggleSaved = {},
        )
    }
}