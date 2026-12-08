package com.example.application.ui.screens.notifications

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.application.domain.model.AppNotification
import com.example.application.ui.navigation.AppNavigator

@Composable
fun NotificationsRoute(
    navigator: AppNavigator,
    notificationsViewModel: NotificationsViewModel,
) {
    val notifications by notificationsViewModel.notifications.collectAsStateWithLifecycle()

    NotificationsScreen(
        notifications = notifications,
        onOpenNotification = navigator::openNotification,
    )
}

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onOpenNotification: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(notifications, key = { it.id }) { notification ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenNotification(notification.id) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(notification.kind.label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Text(notification.title, fontWeight = FontWeight.Bold)
                    Text(notification.message, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(notification.timeLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }
    }
}
