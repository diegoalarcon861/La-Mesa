package com.example.application.ui.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppNavigatorTest {

    private val currentUserId = MutableStateFlow<Int?>(1)
    private val navigator = AppNavigator(currentUserId)

    private val state get() = navigator.state.value

    @Test
    fun startsOnWelcome() {
        assertEquals(AppDestination.Welcome, state.destination)
    }

    @Test
    fun signingInGoesHomeAndSelectsTheUser() {
        navigator.onSignedIn(userId = 5)

        assertEquals(AppDestination.Home, state.destination)
        assertEquals(5, state.selectedUserId)
    }

    @Test
    fun restoredSessionOnlyLeavesWelcome() {
        navigator.goToLogin()
        navigator.onSessionRestored(userId = 1)
        assertEquals(AppDestination.Login, state.destination)

        navigator.onSignedOut()
        navigator.onSessionRestored(userId = 1)
        assertEquals(AppDestination.Home, state.destination)
    }

    @Test
    fun openingOwnProfileShowsMyProfileAndOthersShowUserProfile() {
        navigator.openUserProfile(1)
        assertEquals(AppDestination.MyProfile, state.destination)

        navigator.openUserProfile(2)
        assertEquals(AppDestination.UserProfile, state.destination)
        assertEquals(2, state.selectedUserId)
    }

    @Test
    fun createRecipeClearsSelectionAndBumpsFormToken() {
        navigator.openRecipe(9)
        val tokenBefore = state.recipeFormToken

        navigator.goCreateRecipe()

        assertEquals(AppDestination.CreateRecipe, state.destination)
        assertNull(state.selectedRecipeId)
        assertEquals(tokenBefore + 1, state.recipeFormToken)
    }

    @Test
    fun editRecipeKeepsSelectionAndBumpsFormToken() {
        navigator.goEditRecipe(9)

        assertEquals(AppDestination.EditRecipe, state.destination)
        assertEquals(9, state.selectedRecipeId)
        assertEquals(1, state.recipeFormToken)
    }

    @Test
    fun backFollowsTheDestinationParent() {
        navigator.openRecipe(3)
        navigator.back()
        assertEquals(AppDestination.Home, state.destination)

        navigator.goEditRecipe(3)
        navigator.back()
        assertEquals(AppDestination.RecipeDetail, state.destination)

        navigator.openUserProfile(2)
        navigator.back()
        assertEquals(AppDestination.Discover, state.destination)
    }

    @Test
    fun drawerNavigationToNotificationsClearsSelectedNotification() {
        navigator.openNotification(4)
        assertEquals(4, state.selectedNotificationId)

        navigator.navigateTo(AppDestination.Notifications)

        assertEquals(AppDestination.Notifications, state.destination)
        assertNull(state.selectedNotificationId)
    }

    @Test
    fun drawerNavigationToMyProfileSelectsCurrentUser() {
        navigator.navigateTo(AppDestination.MyProfile)

        assertEquals(AppDestination.MyProfile, state.destination)
        assertEquals(1, state.selectedUserId)
    }

    @Test
    fun signingOutResetsSelectionButKeepsTheFormToken() {
        navigator.onSignedIn(1)
        navigator.goCreateRecipe()

        navigator.onSignedOut()

        assertEquals(AppDestination.Welcome, state.destination)
        assertNull(state.selectedUserId)
        assertNull(state.selectedRecipeId)
        assertEquals(1, state.recipeFormToken)
    }

    @Test
    fun onlyPostLoginDestinationsShowTheAppChrome() {
        val withoutChrome = AppDestination.entries.filterNot { it.showsChrome }

        assertEquals(
            listOf(
                AppDestination.Welcome,
                AppDestination.Onboarding1,
                AppDestination.Onboarding2,
                AppDestination.Login,
                AppDestination.SignUp,
                AppDestination.ForgotPassword,
            ),
            withoutChrome
        )
    }
}
