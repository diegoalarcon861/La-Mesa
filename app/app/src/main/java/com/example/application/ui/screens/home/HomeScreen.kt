package com.example.application.ui.screens.home

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.User
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.screens.recipe.RecipesViewModel
import com.example.application.ui.shell.LocalOpenMenu
import com.example.application.ui.theme.AppTheme
import com.example.application.ui.theme.HomeColors
import com.example.application.ui.theme.Poppins
import kotlin.random.Random

/** Obtiene el estado del Home (recetas de Room y guardadas) y conecta la navegación. */
@Composable
fun HomeRoute(
    navigator: AppNavigator,
    recipesViewModel: RecipesViewModel,
) {
    val recipes by recipesViewModel.recipes.collectAsStateWithLifecycle()
    val savedRecipeIds by recipesViewModel.savedRecipeIds.collectAsStateWithLifecycle()

    LightStatusBarIcons()
    HomeScreen(
        recipes = recipes,
        savedRecipeIds = savedRecipeIds,
        onOpenRecipe = navigator::openRecipe,
        onToggleSaved = recipesViewModel::toggleSaved,
        onOpenMenu = LocalOpenMenu.current,
        onOpenNotifications = navigator::goNotifications,
        // Mientras la galería tipo Pinterest no esté enlazada, "Galería" y "Ver más" llevan a Descubrir.
        onOpenGallery = navigator::goDiscover,
        onSeeMoreInspiration = navigator::goDiscover,
    )
}

/**
 * Pantalla principal, fiel a Figma (node 155:540, frame de 412 x 917):
 * encabezado negro, botones conjuntos, carrusel "Inspírate" y lista "Favoritos de muchos".
 *
 * Todos los datos salen de [recipes] (la base de datos Room). Responsiva: las medidas escalan con la
 * pantalla, el contenido se centra con un ancho máximo y en pantallas anchas la lista usa 2 columnas.
 */
@Composable
fun HomeScreen(
    recipes: List<RecipeWithAuthor>,
    savedRecipeIds: Set<RecipeId>,
    onOpenRecipe: (RecipeId) -> Unit,
    onToggleSaved: (RecipeId) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenGallery: () -> Unit,
    onSeeMoreInspiration: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<HomeFilter?>(null) }
    // Misma semilla = mismo carrusel al girar la pantalla; una semilla nueva al volver a entrar lo renueva.
    val seed = rememberSaveable { Random.nextInt() }

    val inspiration = remember(recipes, seed) { recipes.inspiration(seed) }
    val favorites = remember(recipes, query, filter, savedRecipeIds) {
        recipes.favorites(query, filter, savedRecipeIds)
    }

    BoxWithConstraints(modifier.fillMaxSize().background(HomeColors.page)) {
        // Factor de escala respecto al frame de Figma (412 x 917)
        val s = minOf(maxWidth.value / 412f, maxHeight.value / 800f).coerceIn(0.85f, 1.25f)
        val columns = if (maxWidth >= 840.dp) 2 else 1
        val contentMax = if (columns == 2) 900.dp else 640.dp
        val pad = 21.dp
        // El carrusel llega de borde a borde, pero arranca alineado con el contenido centrado
        val carouselInset = ((maxWidth - contentMax) / 2).coerceAtLeast(0.dp) + pad
        val rows = favorites.chunked(columns)

        LazyColumn(Modifier.fillMaxSize()) {
            item(key = "header") {
                HomeHeader(
                    s = s,
                    contentMax = contentMax,
                    pad = pad,
                    query = query,
                    onQueryChange = { query = it },
                    onOpenMenu = onOpenMenu,
                    onOpenNotifications = onOpenNotifications
                )
            }

            item(key = "today") {
                Centered(contentMax) {
                    Column(Modifier.padding(horizontal = pad)) {
                        Spacer(Modifier.height(20.dp))
                        SectionTitle("¿Qué haremos hoy?", 23.sp)
                        Spacer(Modifier.height(3.dp))
                        FilterChips(
                            selected = filter,
                            onSelect = { filter = it },
                            onOpenGallery = onOpenGallery
                        )
                    }
                }
            }

            if (inspiration.isNotEmpty()) {
                item(key = "inspire_title") {
                    Centered(contentMax) {
                        Column(Modifier.padding(horizontal = pad)) {
                            Spacer(Modifier.height(22.dp))
                            SectionTitle("Inspírate", 20.sp)
                            Spacer(Modifier.height(31.dp))
                        }
                    }
                }
                item(key = "inspire_carousel") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = carouselInset),
                        horizontalArrangement = Arrangement.spacedBy(9.dp * s)
                    ) {
                        items(inspiration, key = { it.recipe.id }) { item ->
                            InspireCard(item, s) { onOpenRecipe(item.recipe.id) }
                        }
                        // Al final del carrusel: "Ver más"
                        item(key = "see_more") { SeeMoreCard(s, onSeeMoreInspiration) }
                    }
                }
            }

            item(key = "favorites_title") {
                Centered(contentMax) {
                    Column(Modifier.padding(horizontal = pad)) {
                        Spacer(Modifier.height(18.dp))
                        SectionTitle("Favoritos de muchos", 20.sp)
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }

            if (favorites.isEmpty()) {
                item(key = "empty") {
                    Centered(contentMax) {
                        Text(
                            text = if (query.isNotBlank()) "No encontramos recetas con esa búsqueda." else "Aún no hay recetas.",
                            fontFamily = Poppins,
                            fontSize = 15.sp,
                            color = HomeColors.muted,
                            modifier = Modifier.padding(horizontal = pad, vertical = 16.dp)
                        )
                    }
                }
            }

            items(rows, key = { row -> row.first().recipe.id }) { row ->
                Centered(contentMax) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = pad, end = pad, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        row.forEach { item ->
                            RecipeRowCard(
                                item = item,
                                saved = item.recipe.id in savedRecipeIds,
                                s = s,
                                onOpen = { onOpenRecipe(item.recipe.id) },
                                onToggleSaved = { onToggleSaved(item.recipe.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            item(key = "bottom") { Spacer(Modifier.height(24.dp)) }
        }
    }
}

/**
 * El encabezado del Home es negro y llega hasta arriba, así que mientras está visible los iconos de la
 * barra de estado (hora, batería…) se ponen claros; al salir se restaura el valor anterior.
 */
@Composable
private fun LightStatusBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            if (controller != null && previous != null) controller.isAppearanceLightStatusBars = previous
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

// ------------------------------------------------------------------------------------------------
// Preview (móvil vertical). Los datos son SOLO de ejemplo para el preview; la app usa los de Room.
// ------------------------------------------------------------------------------------------------

@Preview(name = "Home – móvil vertical", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun HomePhonePreview() {
    val chefs = listOf(
        User(id = 1, name = "Valeria Chef", email = "valeria@demo.com", bio = "Recetas fáciles", avatar = "img_ex"),
        User(id = 2, name = "Martin Pan", email = "martin@demo.com", bio = "Panadería artesanal", avatar = "img_ex"),
        User(id = 3, name = "Sofia Dulce", email = "sofia@demo.com", bio = "Postres caseros", avatar = "img_ex"),
    )
    fun sample(id: Int, chef: Int, title: String, category: String, image: String, rating: Float, rated: Int, saves: Int) =
        RecipeWithAuthor(
            recipe = Recipe(
                id = id, authorId = chefs[chef].id, title = title, description = "Receta de ejemplo",
                category = category, image = image, rating = rating, ratingCount = rated, savesCount = saves,
            ),
            author = chefs[chef],
        )

    val recipes = listOf(
        sample(1, 1, "Pan de masa madre", "Panadería", "stock_bread", 4.8f, 540, 3210),
        sample(2, 0, "Salmón al horno con verduras", "Cena ligera", "stock_salmon", 4.9f, 718, 5390),
        sample(3, 1, "Tacos de pollo crujiente", "Cenas", "stock_tacos", 4.7f, 633, 4120),
        sample(4, 0, "Pasta con pesto casero", "Almuerzo", "stock_pasta", 4.5f, 421, 2475),
        sample(5, 0, "Ensalada tibia de quinoa", "Saludable", "stock_salad", 4.6f, 312, 1840),
        sample(6, 2, "Tarta de limón", "Postres", "stock_tart", 4.3f, 187, 926),
        sample(7, 2, "Sopa cremosa de calabaza", "Sopas", "stock_soup", 4.2f, 96, 384),
    )
    AppTheme {
        HomeScreen(
            recipes = recipes,
            savedRecipeIds = setOf(6),
            onOpenRecipe = {},
            onToggleSaved = {},
            onOpenMenu = {},
            onOpenNotifications = {},
            onOpenGallery = {},
            onSeeMoreInspiration = {},
        )
    }
}