package com.example.application.ui.navigation

import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.UserId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NavigationState(
    val destination: AppDestination = AppDestination.Welcome,
    val selectedUserId: UserId? = null,
    val selectedRecipeId: RecipeId? = null,
    val selectedNotificationId: Int? = null,
    /** Cambia cada vez que se abre el formulario de receta, para reiniciar sus campos. */
    val recipeFormToken: Int = 0,
)

/**
 * Único dueño del estado de navegación. Kotlin puro: no depende de Android ni de Compose,
 * por lo que se puede probar con tests unitarios.
 */
class AppNavigator(
    private val currentUserId: StateFlow<UserId?>,
) {
    private val _state = MutableStateFlow(NavigationState())
    val state: StateFlow<NavigationState> = _state.asStateFlow()

    fun goToOnboarding1() = show(AppDestination.Onboarding1)
    fun goToOnboarding2() = show(AppDestination.Onboarding2)
    fun goToLogin() = show(AppDestination.Login)
    fun goToSignUp() = show(AppDestination.SignUp)
    fun goToForgotPassword() = show(AppDestination.ForgotPassword)
    fun goHome() = show(AppDestination.Home)
    fun goDiscover() = show(AppDestination.Discover)
    fun goSaved() = show(AppDestination.Saved)

    fun goNotifications() = _state.update {
        it.copy(destination = AppDestination.Notifications, selectedNotificationId = null)
    }

    fun openNotification(notificationId: Int) = _state.update {
        it.copy(destination = AppDestination.NotificationDetail, selectedNotificationId = notificationId)
    }

    fun openRecipe(recipeId: RecipeId) = _state.update {
        it.copy(destination = AppDestination.RecipeDetail, selectedRecipeId = recipeId)
    }

    fun openCurrentProfile() = _state.update {
        it.copy(destination = AppDestination.MyProfile, selectedUserId = currentUserId.value)
    }

    fun openUserProfile(userId: UserId) = _state.update {
        it.copy(
            destination = if (userId == currentUserId.value) AppDestination.MyProfile else AppDestination.UserProfile,
            selectedUserId = userId,
        )
    }

    fun goCreateRecipe() = _state.update {
        it.copy(
            destination = AppDestination.CreateRecipe,
            selectedRecipeId = null,
            recipeFormToken = it.recipeFormToken + 1,
        )
    }

    fun goEditRecipe(recipeId: RecipeId) = _state.update {
        it.copy(
            destination = AppDestination.EditRecipe,
            selectedRecipeId = recipeId,
            recipeFormToken = it.recipeFormToken + 1,
        )
    }

    /** Navegación desde el menú lateral o la barra superior. */
    fun navigateTo(destination: AppDestination) {
        when (destination) {
            AppDestination.Notifications -> goNotifications()
            AppDestination.MyProfile -> openCurrentProfile()
            AppDestination.CreateRecipe -> goCreateRecipe()
            else -> show(destination)
        }
    }

    fun back() = show(_state.value.destination.backTarget)

    // Eventos de negocio que cambian la pantalla visible.

    fun onSignedIn(userId: UserId) = _state.update {
        it.copy(destination = AppDestination.Home, selectedUserId = userId)
    }

    fun onSessionRestored(userId: UserId) = _state.update {
        it.copy(
            destination = if (it.destination == AppDestination.Welcome) AppDestination.Home else it.destination,
            selectedUserId = userId,
        )
    }

    fun onSignedOut() = _state.update {
        NavigationState(destination = AppDestination.Welcome, recipeFormToken = it.recipeFormToken)
    }

    fun onPasswordRecoveryRequested() = show(AppDestination.Login)

    fun onProfileUpdated(userId: UserId) = _state.update {
        it.copy(destination = AppDestination.MyProfile, selectedUserId = userId)
    }

    fun onRecipeDeleted() = show(AppDestination.MyProfile)

    private fun show(destination: AppDestination) = _state.update { it.copy(destination = destination) }
}
