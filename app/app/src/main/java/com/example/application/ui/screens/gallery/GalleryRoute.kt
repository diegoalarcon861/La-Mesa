package com.example.application.ui.screens.gallery

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.UserId
import com.example.application.ui.components.LightStatusBarIcons
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.screens.recipe.RecipesViewModel
import com.example.application.ui.shell.LocalOpenMenu
import com.example.application.ui.theme.AppTheme
import com.example.application.ui.theme.GalleryColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Galería de recetas. Al tocar una foto, esa misma foto se expande hasta convertirse en la ficha de la
 * receta (con más recetas debajo para seguir explorando); al volver, se encoge hasta su lugar.
 * Los datos salen de Room a través de [RecipesViewModel].
 */
@Composable
fun GalleryRoute(
    navigator: AppNavigator,
    recipesViewModel: RecipesViewModel,
) {
    val recipes by recipesViewModel.recipes.collectAsStateWithLifecycle()
    val savedRecipeIds by recipesViewModel.savedRecipeIds.collectAsStateWithLifecycle()

    LightStatusBarIcons()
    GalleryHost(
        recipes = recipes,
        savedRecipeIds = savedRecipeIds,
        onOpenFullRecipe = navigator::openRecipe,
        onOpenAuthor = navigator::openUserProfile,
        onToggleSaved = recipesViewModel::toggleSaved,
        onOpenMenu = LocalOpenMenu.current,
    )
}

/** Posiciones (en coordenadas de la ventana) que necesita la animación. No son estado: no recomponen nada. */
private class ExpandGeometry {
    /** Mosaico que se tocó. */
    var origin: Rect? = null

    /** Foto grande dentro de la ficha. */
    var hero: Rect? = null

    /** Esquina superior izquierda de esta pantalla dentro de la ventana. */
    var host: Offset = Offset.Zero
}

private const val OPEN_MILLIS = 450
private const val CLOSE_MILLIS = 380

@Composable
internal fun GalleryHost(
    recipes: List<RecipeWithAuthor>,
    savedRecipeIds: Set<RecipeId>,
    onOpenFullRecipe: (RecipeId) -> Unit,
    onOpenAuthor: (UserId) -> Unit,
    onToggleSaved: (RecipeId) -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Receta abierta (se conserva al girar la pantalla)
    var openedId by rememberSaveable { mutableStateOf<RecipeId?>(null) }
    // Receta cuyo mosaico es el punto de partida de la animación
    var originId by remember { mutableStateOf<RecipeId?>(null) }
    // true mientras la foto "vuela" entre el mosaico y la ficha
    var flying by remember { mutableStateOf(false) }
    // 0 = galería, 1 = ficha abierta
    val expansion = remember { Animatable(if (openedId != null) 1f else 0f) }
    val geometry = remember { ExpandGeometry() }
    val gridState = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()

    val opened = openedId?.let { id -> recipes.firstOrNull { it.recipe.id == id } }

    fun expand(id: RecipeId, from: Rect) {
        geometry.origin = from
        geometry.hero = null
        originId = id
        openedId = id
        flying = true
        scope.launch {
            expansion.snapTo(0f)
            expansion.animateTo(1f, tween(OPEN_MILLIS, easing = FastOutSlowInEasing))
            flying = false
        }
    }

    fun collapseRecipe() {
        if (expansion.targetValue == 0f) return // ya se está cerrando
        // La foto solo regresa volando si la ficha está arriba y es la receta del mosaico de origen;
        // en otro caso la ficha simplemente se desvanece.
        val canFly = geometry.origin != null &&
                originId == openedId &&
                gridState.firstVisibleItemIndex == 0 &&
                gridState.firstVisibleItemScrollOffset == 0
        flying = canFly
        scope.launch {
            expansion.animateTo(0f, tween(CLOSE_MILLIS, easing = FastOutSlowInEasing))
            flying = false
            openedId = null
            gridState.scrollToItem(0)
        }
    }

    fun swapRecipe(id: RecipeId) {
        openedId = id
        scope.launch { gridState.animateScrollToItem(0) }
    }

    // Si la receta abierta desaparece (por ejemplo se borró), se cierra sin animación
    LaunchedEffect(openedId, opened) {
        if (openedId != null && opened == null) {
            openedId = null
            expansion.snapTo(0f)
        }
    }

    // El botón "atrás" del teléfono primero cierra la ficha
    if (!LocalInspectionMode.current) {
        BackHandler(enabled = opened != null) { collapseRecipe() }
    }

    Box(
        modifier
            .fillMaxSize()
            .onGloballyPositioned { geometry.host = it.positionInRoot() }
    ) {
        GalleryScreen(
            recipes = recipes,
            onOpenRecipe = { id, bounds -> expand(id, bounds) }
        )

        if (opened != null) {
            val blocker = remember { MutableInteractionSource() }
            Box(Modifier.fillMaxSize()) {
                // 1) Fondo que aparece y evita tocar la galería de abajo
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = expansion.value }
                        .background(GalleryColors.background)
                        .clickable(interactionSource = blocker, indication = null, onClick = {})
                )

                // 2) La ficha: aparece en la segunda parte de la animación, cuando la foto ya casi llegó
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = ((expansion.value - 0.35f) / 0.65f).coerceIn(0f, 1f) }
                ) {
                    RecipeShowcaseScreen(
                        item = opened,
                        recipes = recipes,
                        savedRecipeIds = savedRecipeIds,
                        heroVisible = !flying,
                        onHeroBounds = { geometry.hero = it },
                        onBack = { collapseRecipe() },
                        onOpenMenu = onOpenMenu,
                        onSelectRecipe = { id -> swapRecipe(id) },
                        onOpenFullRecipe = onOpenFullRecipe,
                        onOpenAuthor = onOpenAuthor,
                        onToggleSaved = onToggleSaved,
                        gridState = gridState,
                    )
                }

                // 3) La foto que se expande (o se encoge) entre el mosaico y la ficha
                if (flying) {
                    ExpandingPhoto(image = opened.recipe.image, expansion = expansion, geometry = geometry)
                }
            }
        }
    }
}

/** Foto que viaja del rectángulo del mosaico al de la foto grande de la ficha, redondeando sus esquinas. */
@Composable
private fun ExpandingPhoto(
    image: String,
    expansion: Animatable<Float, AnimationVector1D>,
    geometry: ExpandGeometry,
) {
    Box(
        Modifier
            .layout { measurable, constraints ->
                val from = geometry.origin ?: Rect.Zero
                val to = geometry.hero ?: from
                val rect = lerpRect(from, to, expansion.value)
                val width = rect.width.roundToInt().coerceAtLeast(1)
                val height = rect.height.roundToInt().coerceAtLeast(1)
                val placeable = measurable.measure(Constraints.fixed(width, height))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.place(
                        (rect.left - geometry.host.x).roundToInt(),
                        (rect.top - geometry.host.y).roundToInt()
                    )
                }
            }
            .graphicsLayer {
                shape = RoundedCornerShape(lerp(20.dp.toPx(), 25.dp.toPx(), expansion.value))
                clip = true
            }
    ) {
        GalleryImage(image, Modifier.fillMaxSize())
    }
}

// ------------------------------------------------------------------------------------------------
// Preview INTERACTIVO: usa el contenedor completo, así que aquí sí se ve la animación.
// En Android Studio pulsa el botón "Interactive" del preview y toca cualquier foto.
// ------------------------------------------------------------------------------------------------

@Preview(name = "Galería – modo interactivo (toca una foto)", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun GalleryInteractivePreview() {
    var saved by remember { mutableStateOf(setOf<RecipeId>()) }
    AppTheme {
        GalleryHost(
            recipes = previewGalleryRecipes(),
            savedRecipeIds = saved,
            onOpenFullRecipe = {},
            onOpenAuthor = {},
            onToggleSaved = { id -> saved = if (id in saved) saved - id else saved + id },
            onOpenMenu = {},
        )
    }
}