package com.example.application.ui.shell

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.example.application.ui.navigation.AppDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    destination: AppDestination,
    isSignedIn: Boolean,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit,
) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    TopAppBar(
        title = { Text(text = destination.title, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onOpenMenu) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_sort_by_size),
                    contentDescription = "Abrir menu",
                    tint = onPrimary
                )
            }
        },
        actions = {
            if (destination != AppDestination.Home) {
                TextButton(onClick = onBack) { Text("Volver", color = onPrimary) }
            }
            if (isSignedIn) {
                TextButton(onClick = onOpenProfile) { Text("Perfil", color = onPrimary) }
                TextButton(onClick = onLogout) { Text("Salir", color = onPrimary) }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = onPrimary,
            navigationIconContentColor = onPrimary,
            actionIconContentColor = onPrimary
        )
    )
}
