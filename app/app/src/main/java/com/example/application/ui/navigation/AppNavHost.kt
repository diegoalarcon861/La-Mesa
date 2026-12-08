package com.example.application.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.ui.screens.auth.AuthViewModel
import com.example.application.ui.screens.auth.ForgotPasswordScreen
import com.example.application.ui.screens.auth.LoginScreen
import com.example.application.ui.screens.auth.SignUpScreen
import com.example.application.ui.screens.discover.DiscoverRoute
import com.example.application.ui.screens.home.HomeRoute
import com.example.application.ui.screens.notifications.NotificationDetailRoute
import com.example.application.ui.screens.notifications.NotificationsRoute
import com.example.application.ui.screens.notifications.NotificationsViewModel
import com.example.application.ui.screens.onboarding.OnboardingScreen
import com.example.application.ui.screens.profile.MyProfileRoute
import com.example.application.ui.screens.profile.ProfileViewModel
import com.example.application.ui.screens.profile.UserProfileRoute
import com.example.application.ui.screens.recipe.RecipeDetailRoute
import com.example.application.ui.screens.recipe.RecipeFormRoute
import com.example.application.ui.screens.recipe.RecipesViewModel
import com.example.application.ui.screens.saved.SavedRoute
import com.example.application.ui.screens.welcome.WelcomeScreen

/** Decide qué pantalla mostrar según el destino actual; no contiene lógica de pantalla. */
@Composable
fun AppNavHost(
    navigator: AppNavigator,
    authViewModel: AuthViewModel,
    recipesViewModel: RecipesViewModel,
    profileViewModel: ProfileViewModel,
    notificationsViewModel: NotificationsViewModel,
) {
    val navigation by navigator.state.collectAsStateWithLifecycle()

    when (navigation.destination) {
        AppDestination.Welcome -> WelcomeScreen(
            onStart = navigator::goToOnboarding1,
            onLogin = navigator::goToLogin,
        )

        AppDestination.Onboarding1 -> OnboardingScreen(
            title = "Comparte tus recetas",
            subtitle = "Publica paso a paso y conecta con personas que aman cocinar.",
            onNext = navigator::goToOnboarding2,
            onSkip = navigator::goToLogin,
        )

        AppDestination.Onboarding2 -> OnboardingScreen(
            title = "Descubre nuevos sabores",
            subtitle = "Explora perfiles, guarda recetas y construye tu recetario social.",
            onNext = navigator::goToSignUp,
            onSkip = navigator::goToLogin,
        )

        AppDestination.Login -> LoginScreen(
            onLogin = authViewModel::login,
            onOpenSignUp = navigator::goToSignUp,
            onForgotPassword = navigator::goToForgotPassword,
        )

        AppDestination.SignUp -> SignUpScreen(
            onSignUp = authViewModel::register,
            onOpenLogin = navigator::goToLogin,
        )

        AppDestination.ForgotPassword -> ForgotPasswordScreen(
            onRecover = authViewModel::recoverPassword,
            onBackToLogin = navigator::goToLogin,
        )

        AppDestination.Home -> HomeRoute(navigator, recipesViewModel)
        AppDestination.Discover -> DiscoverRoute(navigator, recipesViewModel)
        AppDestination.RecipeDetail -> RecipeDetailRoute(navigator, recipesViewModel)
        AppDestination.CreateRecipe -> RecipeFormRoute(isEditing = false, navigator, recipesViewModel)
        AppDestination.EditRecipe -> RecipeFormRoute(isEditing = true, navigator, recipesViewModel)
        AppDestination.MyProfile -> MyProfileRoute(navigator, profileViewModel, recipesViewModel)
        AppDestination.UserProfile -> UserProfileRoute(navigator, profileViewModel, recipesViewModel)
        AppDestination.Notifications -> NotificationsRoute(navigator, notificationsViewModel)
        AppDestination.NotificationDetail -> NotificationDetailRoute(navigator, notificationsViewModel)
        AppDestination.Saved -> SavedRoute(navigator, recipesViewModel)
    }
}