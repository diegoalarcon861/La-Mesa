package com.example.application.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.example.application.ui.navigation.AppDestination
import kotlinx.coroutines.launch

/**
 * Acción que abre el menú lateral. Las pantallas con encabezado propio (como el Home) la leen
 * para tener su botón de menú sin conocer el estado del Scaffold.
 */
val LocalOpenMenu = staticCompositionLocalOf<() -> Unit> { {} }

/** Marco común de la app: menú lateral, barra superior, mensajes y contenedor del contenido. */
@Composable
fun AppScaffold(
    destination: AppDestination,
    isSignedIn: Boolean,
    snackbarHostState: SnackbarHostState,
    onNavigate: (AppDestination) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    content: @Composable () -> Unit,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        gesturesEnabled = destination.showsChrome,
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                destination = destination,
                isSignedIn = isSignedIn,
                onNavigate = onNavigate,
                onLogout = onLogout,
                onCloseDrawer = { scope.launch { drawerState.close() } },
            )
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (destination.showsTopBar) {
                    AppTopBar(
                        destination = destination,
                        isSignedIn = isSignedIn,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onBack = onBack,
                        onOpenProfile = { onNavigate(AppDestination.MyProfile) },
                        onLogout = onLogout,
                    )
                }
            }
        ) { padding ->
            // Las pantallas a sangre (Home, Login, Galería) quitan el margen de la barra de estado y/o de navegación:
            // ellas mismas respetan esas zonas con statusBarsPadding() / navigationBarsPadding().
            val layoutDirection = LocalLayoutDirection.current
            val contentPadding = if (destination.drawsBehindStatusBar || destination.drawsBehindNavigationBar) {
                PaddingValues(
                    start = padding.calculateStartPadding(layoutDirection),
                    end = padding.calculateEndPadding(layoutDirection),
                    top = if (destination.drawsBehindStatusBar) 0.dp else padding.calculateTopPadding(),
                    bottom = if (destination.drawsBehindNavigationBar) 0.dp else padding.calculateBottomPadding(),
                )
            } else {
                padding
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CompositionLocalProvider(
                        LocalOpenMenu provides { scope.launch { drawerState.open() } }
                    ) {
                        content()
                    }
                }
            }
        }
    }
}