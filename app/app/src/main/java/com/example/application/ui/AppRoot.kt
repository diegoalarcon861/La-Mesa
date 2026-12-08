package com.example.application.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.ui.navigation.AppNavHost
import com.example.application.ui.screens.auth.AuthViewModel
import com.example.application.ui.screens.notifications.NotificationsViewModel
import com.example.application.ui.screens.profile.ProfileViewModel
import com.example.application.ui.screens.recipe.RecipesViewModel
import com.example.application.ui.shell.AppScaffold
import com.example.application.ui.shell.ShellViewModel

/** Raíz de la interfaz: une el marco de la app con el contenido de cada destino. */
@Composable
fun AppRoot(
    shell: ShellViewModel,
    authViewModel: AuthViewModel,
    recipesViewModel: RecipesViewModel,
    profileViewModel: ProfileViewModel,
    notificationsViewModel: NotificationsViewModel,
) {
    val navigator = shell.navigator
    val navigation by navigator.state.collectAsStateWithLifecycle()
    val currentUser by profileViewModel.currentUser.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(shell.messenger) {
        shell.messenger.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    AppScaffold(
        destination = navigation.destination,
        isSignedIn = currentUser != null,
        snackbarHostState = snackbarHostState,
        onNavigate = navigator::navigateTo,
        onBack = navigator::back,
        onLogout = authViewModel::logout,
    ) {
        AppNavHost(
            navigator = navigator,
            authViewModel = authViewModel,
            recipesViewModel = recipesViewModel,
            profileViewModel = profileViewModel,
            notificationsViewModel = notificationsViewModel,
        )
    }
}
