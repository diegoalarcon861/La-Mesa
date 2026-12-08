package com.example.application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.application.di.AppContainer
import com.example.application.di.ViewModelFactories
import com.example.application.ui.AppRoot
import com.example.application.ui.screens.auth.AuthViewModel
import com.example.application.ui.screens.notifications.NotificationsViewModel
import com.example.application.ui.screens.profile.ProfileViewModel
import com.example.application.ui.screens.recipe.RecipesViewModel
import com.example.application.ui.shell.ShellViewModel
import com.example.application.ui.theme.AppTheme

class MainActivity : ComponentActivity() {

    private val container: AppContainer
        get() = (application as RecetasApplication).container

    private val shellViewModel: ShellViewModel by viewModels { ViewModelFactories.shell(container) }

    private val featuresFactory by lazy { ViewModelFactories.features(container, shellViewModel) }

    private val authViewModel: AuthViewModel by viewModels { featuresFactory }
    private val recipesViewModel: RecipesViewModel by viewModels { featuresFactory }
    private val profileViewModel: ProfileViewModel by viewModels { featuresFactory }
    private val notificationsViewModel: NotificationsViewModel by viewModels { featuresFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppTheme {
                AppRoot(
                    shell = shellViewModel,
                    authViewModel = authViewModel,
                    recipesViewModel = recipesViewModel,
                    profileViewModel = profileViewModel,
                    notificationsViewModel = notificationsViewModel,
                )
            }
        }
    }
}
