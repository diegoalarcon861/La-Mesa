package com.example.application.ui.screens.gallery

import androidx.compose.ui.geometry.Rect
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.testutil.testRecipe
import com.example.application.testutil.testUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GalleryFeedTest {

    private fun item(id: Int, category: String, title: String = "Receta $id") =
        RecipeWithAuthor(testRecipe(id = id, title = title).copy(category = category), testUser())

    private val tarta = item(1, "Postres")
    private val pasta = item(2, "Almuerzo")
    private val flan = item(3, "Postres")
    private val sinCategoria = item(4, "   ")
    private val all = listOf(tarta, pasta, flan, sinCategoria)

    @Test
    fun galleryShowsEveryRecipeNewestFirstWhenNoCategoryIsChosen() {
        assertEquals(listOf(4, 3, 2, 1), all.galleryItems(category = null).map { it.recipe.id })
    }

    @Test
    fun galleryFiltersByTheChosenCategory() {
        assertEquals(listOf(flan, tarta), all.galleryItems(category = "Postres"))
    }

    @Test
    fun galleryIgnoresSpacesAroundTheCategory() {
        val padded = item(5, "  Postres ")

        assertEquals(listOf(padded), listOf(padded, pasta).galleryItems(category = "Postres"))
    }

    @Test
    fun categoriesAreDistinctSortedAndNeverBlank() {
        assertEquals(listOf("Almuerzo", "Postres"), all.galleryCategories())
    }

    @Test
    fun emptyListHasNoItemsNorCategories() {
        assertTrue(emptyList<RecipeWithAuthor>().galleryItems(null).isEmpty())
        assertTrue(emptyList<RecipeWithAuthor>().galleryCategories().isEmpty())
    }

    @Test
    fun tileRatioStaysInsideTheFigmaRange() {
        (1..200).forEach { id ->
            val ratio = tileRatioFor(id)
            assertTrue("id $id -> $ratio", ratio in 0.78f..1.43f)
        }
    }

    @Test
    fun tileRatioIsStableForTheSameRecipe() {
        assertEquals(tileRatioFor(17), tileRatioFor(17), 0f)
    }

    @Test
    fun tileRatiosVaryBetweenRecipes() {
        val distinct = (1..20).map { tileRatioFor(it) }.toSet()

        assertTrue("solo ${distinct.size} proporciones distintas", distinct.size >= 4)
    }

    // ---- Muro debajo de la receta abierta ----

    @Test
    fun moreFromFeedLeavesOutTheOpenedRecipe() {
        val result = all.moreFromFeed(current = tarta, query = "")

        assertTrue(tarta !in result)
        assertEquals(3, result.size)
    }

    @Test
    fun moreFromFeedPutsTheSameCategoryFirstThenTheRestNewestFirst() {
        val a = item(1, "Cenas")
        val b = item(2, "Cenas")
        val c = item(3, "Postres")
        val d = item(4, "Cenas")

        val result = listOf(a, b, c, d).moreFromFeed(current = b, query = "")

        assertEquals(listOf(d, a, c), result)
    }

    @Test
    fun moreFromFeedWithoutCategoryJustUsesNewestFirst() {
        val current = item(9, "  ")

        val result = (all + current).moreFromFeed(current = current, query = "")

        assertEquals(listOf(4, 3, 2, 1), result.map { it.recipe.id })
    }

    @Test
    fun moreFromFeedFollowsTheSearchBox() {
        val result = all.moreFromFeed(current = pasta, query = "postres")

        assertEquals(listOf(flan, tarta), result)
    }

    // ---- Animación de expansión ----

    @Test
    fun lerpRectStartsAtOriginAndEndsAtTarget() {
        val from = Rect(0f, 0f, 100f, 100f)
        val to = Rect(100f, 200f, 300f, 400f)

        assertEquals(from, lerpRect(from, to, 0f))
        assertEquals(to, lerpRect(from, to, 1f))
    }

    @Test
    fun lerpRectMovesHalfwayAtHalf() {
        val from = Rect(0f, 0f, 100f, 100f)
        val to = Rect(100f, 200f, 300f, 400f)

        assertEquals(Rect(50f, 100f, 200f, 250f), lerpRect(from, to, 0.5f))
    }

    @Test
    fun compactCountAbbreviatesThousandsAndMillions() {
        assertEquals("950", compactCount(950))
        assertEquals("3K", compactCount(3000))
        assertEquals("3.2K", compactCount(3210))
        assertEquals("1.2M", compactCount(1_200_000))
    }
}