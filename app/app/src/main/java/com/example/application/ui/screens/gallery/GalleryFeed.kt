package com.example.application.ui.screens.gallery

import androidx.compose.ui.geometry.Rect
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.ui.screens.discover.filterByQuery
import kotlin.math.abs

/**
 * Proporciones alto/ancho de los mosaicos, tomadas de las tarjetas del diseño de Figma (0.78 a 1.43).
 * No se conoce el tamaño real de cada foto antes de cargarla, así que cada receta recibe siempre la
 * misma proporción según su id; la foto se recorta para llenarla.
 */
private val TileRatios = floatArrayOf(1.21f, 1.05f, 1.43f, 0.92f, 1.12f, 0.78f, 1.30f)

internal fun tileRatioFor(id: RecipeId): Float = TileRatios[abs(id * 5 + id / 3) % TileRatios.size]

/** Categorías distintas que existen en las recetas guardadas en Room, en orden alfabético. */
internal fun List<RecipeWithAuthor>.galleryCategories(): List<String> =
    map { it.recipe.category.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .sorted()

/** Recetas del muro: de la más nueva a la más vieja y, si se eligió una categoría, solo esa. */
internal fun List<RecipeWithAuthor>.galleryItems(category: String?): List<RecipeWithAuthor> =
    filter { category == null || it.recipe.category.trim() == category }
        .sortedByDescending { it.recipe.id }

/**
 * Muro que se ve debajo de la receta abierta: todas menos [current], primero las de su misma categoría
 * y después el resto, cada grupo de la más nueva a la más vieja. [query] filtra con el buscador.
 */
internal fun List<RecipeWithAuthor>.moreFromFeed(
    current: RecipeWithAuthor,
    query: String,
): List<RecipeWithAuthor> {
    val category = current.recipe.category.trim()
    return filter { it.recipe.id != current.recipe.id }
        .filterByQuery(query)
        .sortedWith(
            compareByDescending<RecipeWithAuthor> { category.isNotEmpty() && it.recipe.category.trim() == category }
                .thenByDescending { it.recipe.id }
        )
}

/** Rectángulo intermedio entre [from] y [to]; [fraction] 0 = [from], 1 = [to]. Mueve la foto al abrir y cerrar. */
internal fun lerpRect(from: Rect, to: Rect, fraction: Float): Rect = Rect(
    left = from.left + (to.left - from.left) * fraction,
    top = from.top + (to.top - from.top) * fraction,
    right = from.right + (to.right - from.right) * fraction,
    bottom = from.bottom + (to.bottom - from.bottom) * fraction,
)