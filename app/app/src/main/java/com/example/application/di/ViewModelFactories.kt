package com.example.application.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.application.ui.screens.auth.AuthViewModel
import com.example.application.ui.screens.notifications.NotificationsViewModel
import com.example.application.ui.screens.profile.ProfileViewModel
import com.example.application.ui.screens.recipe.RecipesViewModel
import com.example.application.ui.shell.ShellViewModel

object ViewModelFactories {

    fun shell(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { ShellViewModel(container.sessionRepository) }
    }

    fun features(container: AppContainer, shell: ShellViewModel): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                AuthViewModel(
                    userRepository = container.userRepository,
                    sessionRepository = container.sessionRepository,
                    bootstrap = container.bootstrap,
                    navigator = shell.navigator,
                    messenger = shell.messenger,
                )
            }
            initializer {
                RecipesViewModel(
                    recipeRepository = container.recipeRepository,
                    sessionRepository = container.sessionRepository,
                    navigator = shell.navigator,
                    messenger = shell.messenger,
                )
            }
            initializer {
                ProfileViewModel(
                    userRepository = container.userRepository,
                    sessionRepository = container.sessionRepository,
                    navigator = shell.navigator,
                )
            }
            initializer {
                NotificationsViewModel(
                    recipeRepository = container.recipeRepository,
                    navigator = shell.navigator,
                )
            }
        }
}
