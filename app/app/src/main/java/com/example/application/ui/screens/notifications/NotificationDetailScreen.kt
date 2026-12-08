package com.example.application.ui.screens.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.AppNotification
import com.example.application.domain.model.RecipeId
import com.example.application.ui.components.CenteredMessage
import com.example.application.ui.components.PrimaryActionButton
import com.example.application.ui.navigation.AppNavigator

@Composable
fun NotificationDetailRoute(
    navigator: AppNavigator,
    notificationsViewModel: NotificationsViewModel,
) {
    val notification by notificationsViewModel.selectedNotification.collectAsStateWithLifecycle()

    NotificationDetailScreen(
        notification = notification,
        onOpenRecipe = navigator::openRecipe,
    )
}

@Composable
fun NotificationDetailScreen(
    notification: AppNotification?,
    onOpenRecipe: (RecipeId) -> Unit,
) {
    if (notification == null) {
        CenteredMessage("Notificacion no encontrada")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(notification.kind.label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        Text(notification.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(notification.message, style = MaterialTheme.typography.bodyLarge)
        Text("Recibida ${notification.timeLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant)

        notification.recipeId?.let { recipeId ->
            PrimaryActionButton(
                onClick = { onOpenRecipe(recipeId) },
                text = "Abrir receta relacionada"
            )
        }
    }
}
