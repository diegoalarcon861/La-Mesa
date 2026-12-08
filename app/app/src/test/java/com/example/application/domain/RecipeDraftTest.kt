package com.example.application.domain

import com.example.application.domain.model.PLACEHOLDER_IMAGE
import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeDraft
import com.example.application.domain.model.updatedWith
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeDraftTest {

    @Test
    fun draftNeedsTitleAndDescriptionToBePublishable() {
        assertTrue(RecipeDraft("Titulo", "Descripcion", "", "").isPublishable)
        assertFalse(RecipeDraft("  ", "Descripcion", "", "").isPublishable)
        assertFalse(RecipeDraft("Titulo", "", "", "").isPublishable)
    }

    @Test
    fun normalizedForCreationTrimsAndAppliesDefaults() {
        val normalized = RecipeDraft("  Pan  ", "  Masa madre ", "", "").normalizedForCreation()

        assertEquals("Pan", normalized.title)
        assertEquals("Masa madre", normalized.description)
        assertEquals("General", normalized.category)
        assertEquals(PLACEHOLDER_IMAGE, normalized.image)
    }

    @Test
    fun normalizedForCreationKeepsProvidedCategoryAndImage() {
        val normalized = RecipeDraft("Pan", "Masa", "Panaderia", "content://foto").normalizedForCreation()

        assertEquals("Panaderia", normalized.category)
        assertEquals("content://foto", normalized.image)
    }

    @Test
    fun updatedWithKeepsCurrentCategoryAndImageWhenDraftIsBlank() {
        val current = Recipe(1, 7, "Viejo", "Desc vieja", "Postres", "stock_tart")

        val updated = current.updatedWith(RecipeDraft(" Nuevo ", " Desc nueva ", "", ""))

        assertEquals(1, updated.id)
        assertEquals(7, updated.authorId)
        assertEquals("Nuevo", updated.title)
        assertEquals("Desc nueva", updated.description)
        assertEquals("Postres", updated.category)
        assertEquals("stock_tart", updated.image)
    }
}
