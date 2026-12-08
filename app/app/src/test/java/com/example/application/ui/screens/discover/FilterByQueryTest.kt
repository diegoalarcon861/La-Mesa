package com.example.application.ui.screens.discover

import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.testutil.testRecipe
import com.example.application.testutil.testUser
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterByQueryTest {

    private val pan = RecipeWithAuthor(testRecipe(1, title = "Pan de masa madre"), testUser(1, name = "Martin Pan"))
    private val tarta = RecipeWithAuthor(
        testRecipe(2, title = "Tarta de limon").copy(category = "Postres"),
        testUser(2, name = "Sofia Dulce"),
    )
    private val all = listOf(pan, tarta)

    @Test
    fun blankQueryReturnsEverything() {
        assertEquals(all, all.filterByQuery("   "))
    }

    @Test
    fun matchesTitleIgnoringCase() {
        assertEquals(listOf(tarta), all.filterByQuery("LIMON"))
    }

    @Test
    fun matchesCategory() {
        assertEquals(listOf(tarta), all.filterByQuery("postres"))
    }

    @Test
    fun matchesAuthorName() {
        assertEquals(listOf(tarta), all.filterByQuery("sofia"))
    }

    @Test
    fun returnsEmptyWhenNothingMatches() {
        assertEquals(emptyList<RecipeWithAuthor>(), all.filterByQuery("sushi"))
    }
}
