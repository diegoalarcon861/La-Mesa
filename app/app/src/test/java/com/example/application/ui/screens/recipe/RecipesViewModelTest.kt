package com.example.application.ui.screens.recipe

import com.example.application.domain.model.RecipeDraft
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.testutil.FakeRecipeRepository
import com.example.application.testutil.FakeSessionRepository
import com.example.application.testutil.MainDispatcherRule
import com.example.application.testutil.testRecipe
import com.example.application.testutil.testUser
import com.example.application.ui.navigation.AppDestination
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.shell.Messenger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class RecipesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class Setup(signedInUserId: Int?, initial: List<RecipeWithAuthor> = emptyList()) {
        val repository = FakeRecipeRepository(initial)
        val session = FakeSessionRepository(signedInUserId)
        val navigator = AppNavigator(session.currentUserId)
        val messenger = Messenger()
        val viewModel = RecipesViewModel(repository, session, navigator, messenger)
    }

    @Test
    fun createRecipeWithoutSessionAsksToSignIn() = runTest {
        val setup = Setup(signedInUserId = null)

        setup.viewModel.createRecipe(RecipeDraft("Pan", "Masa", "", ""))

        assertEquals("Inicia sesion para publicar", setup.messenger.messages.first())
    }

    @Test
    fun createRecipeWithBlankTitleAsksToCompleteTheForm() = runTest {
        val setup = Setup(signedInUserId = 1)

        setup.viewModel.createRecipe(RecipeDraft("  ", "Masa", "", ""))

        assertEquals("Completa titulo y descripcion", setup.messenger.messages.first())
    }

    @Test
    fun createRecipeStoresNormalizedDraftAndOpensIt() = runTest {
        val setup = Setup(signedInUserId = 1)

        setup.viewModel.createRecipe(RecipeDraft(" Pan ", "Masa", "", ""))
        advanceUntilIdle()

        val stored = setup.repository.getById(1)
        assertNotNull(stored)
        assertEquals("Pan", stored?.title)
        assertEquals("General", stored?.category)
        assertEquals(AppDestination.RecipeDetail, setup.navigator.state.value.destination)
        assertEquals(1, setup.navigator.state.value.selectedRecipeId)
    }

    @Test
    fun onlyTheAuthorCanDeleteARecipe() = runTest {
        val foreign = RecipeWithAuthor(testRecipe(id = 5, authorId = 2), testUser(id = 2))
        val setup = Setup(signedInUserId = 1, initial = listOf(foreign))
        setup.navigator.openRecipe(5)

        setup.viewModel.deleteSelectedRecipe()

        assertEquals("Solo puedes eliminar tus recetas", setup.messenger.messages.first())
        assertNotNull(setup.repository.getById(5))
    }

    @Test
    fun authorDeletesTheirRecipeAndLandsOnTheirProfile() = runTest {
        val own = RecipeWithAuthor(testRecipe(id = 5, authorId = 1), testUser(id = 1))
        val setup = Setup(signedInUserId = 1, initial = listOf(own))
        setup.navigator.openRecipe(5)
        setup.viewModel.toggleSaved(5)

        setup.viewModel.deleteSelectedRecipe()

        assertNull(setup.repository.getById(5))
        assertEquals(emptySet<Int>(), setup.viewModel.savedRecipeIds.value)
        assertEquals(AppDestination.MyProfile, setup.navigator.state.value.destination)
    }

    @Test
    fun toggleSavedAddsAndRemovesTheRecipe() = runTest {
        val setup = Setup(signedInUserId = 1)

        setup.viewModel.toggleSaved(3)
        assertEquals(setOf(3), setup.viewModel.savedRecipeIds.value)

        setup.viewModel.toggleSaved(3)
        assertEquals(emptySet<Int>(), setup.viewModel.savedRecipeIds.value)
    }
}
