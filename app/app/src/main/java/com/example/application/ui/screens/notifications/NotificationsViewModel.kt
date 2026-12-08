package com.example.application.ui.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.domain.model.AppNotification
import com.example.application.domain.notification.buildNotifications
import com.example.application.domain.repository.RecipeRepository
import com.example.application.ui.common.toStateFlow
import com.example.application.ui.navigation.AppNavigator
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class NotificationsViewModel(
    recipeRepository: RecipeRepository,
    navigator: AppNavigator,
) : ViewModel() {

    val notifications: StateFlow<List<AppNotification>> = recipeRepository.observeRecipes()
        .map { recipes -> buildNotifications(recipes) }
        .toStateFlow(viewModelScope, emptyList())

    val selectedNotification: StateFlow<AppNotification?> =
        combine(notifications, navigator.state) { all, navigation ->
            all.firstOrNull { it.id == navigation.selectedNotificationId }
        }.toStateFlow(viewModelScope, null)
}
