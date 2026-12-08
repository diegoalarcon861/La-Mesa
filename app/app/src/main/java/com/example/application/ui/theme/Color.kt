package com.example.application.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta del diseño (Figma, frame "Paleta"). Es la ÚNICA fuente de estos colores: el resto del
 * proyecto los referencia desde aquí en lugar de repetir el hexadecimal.
 */
object Paleta {
    val terracota = Color(0xFFE76F51)
    val negroSuave = Color(0xFF1A1A1A)
    val arena = Color(0xFFC9B99A)
    val grisCalido = Color(0xFF6B6358)
    val negroBase = Color(0xFF0E0E0E)
    val grisOscuro = Color(0xFF262422)
    val mostaza = Color(0xFFE9C46A)
    val fondo = Color(0xFFF8F8F8)
}

/** Tonos que los diseños usan pero que no forman parte de la paleta principal. */
object Complementarios {
    /** Texto sobre fondos oscuros y botones circulares del Home. */
    val crema = Color(0xFFF5EFE4)

    /** Campos de texto sobre la hoja de arena del login. */
    val campo = Color(0xFFBEAF92)
}

/** Colores del tema de Material, construidos a partir de la [Paleta]. */
object AppColors {
    val primary = Paleta.terracota
    val primaryLight = Color(0xFFF6B8A9)
    val primaryDark = Color(0xFFC94A2A)

    val secondary = Paleta.mostaza
    val secondaryLight = Color(0xFFF3DC9C)
    val secondaryDark = Color(0xFFB7902F)

    val tertiary = Paleta.grisCalido
    val tertiaryLight = Paleta.arena
    val tertiaryDark = Paleta.grisOscuro

    val background = Paleta.fondo
    val surface = Color(0xFFFFFFFF)
    val surfaceVariant = Complementarios.crema

    val onPrimary = Color(0xFFFFFFFF)
    val onSecondary = Color(0xFF2F2508)
    val onBackground = Paleta.negroSuave

    val error = Color(0xFFB3261E)
    val onError = Color(0xFFFFFFFF)
    val errorContainer = Color(0xFFF9DEDC)
    val onErrorContainer = Color(0xFF410E0B)

    val outline = Paleta.arena
    /** Arena aclarada. */
    val outlineVariant = Color(0xFFE4DCCC)
}

/** Colores propios de la pantalla de bienvenida (fondo oscuro). */
object WelcomeColors {
    val backgroundTop = Paleta.negroSuave
    val backgroundBottom = Paleta.negroBase
    val title = Color(0xFFFFFFFF)
    val subtitle = Paleta.grisCalido
    /** Texto secundario más claro (el enlace "¿Ya tienes una cuenta?"). */
    val hint = Color(0xFFBEB7AD)
}

/** Colores propios del Home (encabezado oscuro, tarjetas y buscador). */
object HomeColors {
    val header = Paleta.negroSuave
    val page = Paleta.fondo
    val cream = Complementarios.crema
    val panel = Paleta.grisOscuro
    /** Iconos y texto de ayuda del buscador (color del kit de Material usado en Figma). */
    val muted = Color(0xFF49454F)
    val star = Color(0xFFFFC107)
}

/** Colores propios de la galería y de la ficha de receta (la "mesa" oscura). */
object GalleryColors {
    val background = Paleta.grisOscuro
    /** rgba(248, 248, 255, 0.53) */
    val title = Color(0x87F8F8FF)
    val cream = Complementarios.crema
    /** Fondo de la tarjeta de la receta abierta. */
    val card = Paleta.negroSuave
    /** Botón circular de regreso (círculo de la esquina superior izquierda del diseño). */
    val backButton = Color(0xFFCCB3B3)
}

/** Colores propios del inicio de sesión: foto oscurecida y hoja de arena. */
object LoginColors {
    val sheet = Paleta.arena
    val field = Complementarios.campo
    val label = Paleta.grisCalido
    val input = Paleta.grisOscuro
    val photoShade = Color.Black.copy(alpha = 0.2f)
}