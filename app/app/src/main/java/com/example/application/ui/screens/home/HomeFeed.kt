package com.example.application.ui.screens.home


import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.ui.screens.discover.filterByQuery
import kotlin.random.Random

/** Máximo de recetas que muestra la lista "Favoritos de muchos". */
internal const val HOME_LIST_LIMIT = 10

/** Cuántas recetas aleatorias muestra el carrusel "Inspírate". */
internal const val INSPIRATION_COUNT = 4

/** Botones conjuntos de "¿Qué haremos hoy?". "Galería" no filtra: abre otra pantalla. */
internal enum class HomeFilter(val label: String) {
    ForYou("Para ti"),
    Recent("Reciente"),
    Gallery("Galería"),
    Popular("Popular"),
}

/** Recetas del carrusel: siempre las mismas para una misma [seed], así no cambian al girar la pantalla. */
internal fun List<RecipeWithAuthor>.inspiration(
    seed: Int,
    count: Int = INSPIRATION_COUNT,
): List<RecipeWithAuthor> = shuffled(Random(seed)).take(count)

/**
 * Recetas de la lista principal, con el orden del filtro elegido y el texto del buscador.
 *
 * - Sin filtro o [HomeFilter.Popular]: las más guardadas primero (después mejor calificadas).
 * - [HomeFilter.Recent]: de la más nueva a la más vieja.
 * - [HomeFilter.ForYou]: primero las categorías de las recetas que la persona ya guardó.
 */
internal fun List<RecipeWithAuthor>.favorites(
    query: String,
    filter: HomeFilter?,
    savedRecipeIds: Set<RecipeId>,
    limit: Int = HOME_LIST_LIMIT,
): List<RecipeWithAuthor> {
    val matching = filterByQuery(query)
    val ordered = when (filter) {
        HomeFilter.Recent -> matching.sortedByDescending { it.recipe.id }

        HomeFilter.ForYou -> {
            val likedCategories = this
                .filter { it.recipe.id in savedRecipeIds }
                .map { it.recipe.category }
                .toSet()
            matching.sortedWith(
                compareByDescending<RecipeWithAuthor> { it.recipe.category in likedCategories }
                    .thenByDescending { it.recipe.rating }
                    .thenByDescending { it.recipe.id }
            )
        }

        else -> matching.sortedWith(
            compareByDescending<RecipeWithAuthor> { it.recipe.savesCount }
                .thenByDescending { it.recipe.rating }
                .thenByDescending { it.recipe.id }
        )
    }
    return ordered.take(limit)
}