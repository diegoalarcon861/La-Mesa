package com.example.application.ui.navigation

enum class AppDestination(
    val title: String,
    /** `false` para las pantallas previas al inicio de sesión (sin barra superior ni menú). */
    val showsChrome: Boolean = true,
    /** `false` si la pantalla trae su propio encabezado en lugar de la barra superior estándar. */
    val showsTopBar: Boolean = showsChrome,
    /** `true` si la pantalla dibuja su encabezado detrás de la barra de estado (sin margen superior). */
    val drawsBehindStatusBar: Boolean = false,
    /** `true` si la pantalla dibuja su fondo detrás de la barra de navegación (sin margen inferior). */
    val drawsBehindNavigationBar: Boolean = false,
) {
    Welcome("Recetas", showsChrome = false),
    Onboarding1("Recetas", showsChrome = false),
    Onboarding2("Recetas", showsChrome = false),
    Login("Recetas", showsChrome = false, drawsBehindStatusBar = true, drawsBehindNavigationBar = true),
    SignUp("Recetas", showsChrome = false),
    ForgotPassword("Recetas", showsChrome = false),
    Home("Inicio", showsTopBar = false, drawsBehindStatusBar = true),
    Discover("Descubrir"),
    RecipeDetail("Receta"),
    CreateRecipe("Nueva receta"),
    EditRecipe("Editar receta"),
    MyProfile("Mi perfil"),
    UserProfile("Perfil"),
    Notifications("Notificaciones"),
    NotificationDetail("Detalle"),
    Saved("Guardadas");

    /** Pantalla a la que se vuelve al pulsar "Volver". */
    val backTarget: AppDestination
        get() = when (this) {
            Onboarding1 -> Welcome
            Onboarding2 -> Onboarding1
            Login -> Welcome
            SignUp -> Login
            ForgotPassword -> Login
            Discover -> Home
            Notifications -> Home
            NotificationDetail -> Notifications
            Saved -> Home
            RecipeDetail -> Home
            UserProfile -> Discover
            MyProfile -> Home
            CreateRecipe -> MyProfile
            EditRecipe -> RecipeDetail
            else -> Home
        }
}