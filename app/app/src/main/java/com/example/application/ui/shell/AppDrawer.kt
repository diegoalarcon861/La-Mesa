package com.example.application.ui.shell

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.application.ui.navigation.AppDestination

private data class DrawerEntry(val label: String, val destination: AppDestination)

private val DrawerEntries = listOf(
    DrawerEntry("Inicio", AppDestination.Home),
    DrawerEntry("Descubrir", AppDestination.Discover),
    DrawerEntry("Recetas guardadas", AppDestination.Saved),
    DrawerEntry("Notificaciones", AppDestination.Notifications),
    DrawerEntry("Mi perfil", AppDestination.MyProfile),
    DrawerEntry("Nueva receta", AppDestination.CreateRecipe),
)

@Composable
fun AppDrawer(
    destination: AppDestination,
    isSignedIn: Boolean,
    onNavigate: (AppDestination) -> Unit,
    onLogout: () -> Unit,
    onCloseDrawer: () -> Unit,
) {
    ModalDrawerSheet {
        Text(
            text = "Menú",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        HorizontalDivider()
        DrawerEntries.forEach { entry ->
            NavigationDrawerItem(
                label = { Text(entry.label) },
                selected = destination == entry.destination,
                onClick = {
                    onCloseDrawer()
                    onNavigate(entry.destination)
                }
            )
        }
        if (isSignedIn) {
            NavigationDrawerItem(
                label = { Text("Salir") },
                selected = false,
                onClick = {
                    onCloseDrawer()
                    onLogout()
                }
            )
        }
    }
}
