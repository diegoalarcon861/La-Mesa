package com.example.application.ui.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * Tipografía del diseño de Figma: Poppins (Regular / Medium / SemiBold).
 *
 * Mientras no agregues los archivos de la fuente se usa la fuente por defecto del sistema.
 * Para activar Poppins:
 *  1. Descarga Poppins de Google Fonts y copia en res/font/ (minúsculas y con guion bajo):
 *     poppins_regular.ttf, poppins_medium.ttf, poppins_semibold.ttf
 *  2. Reemplaza la línea de abajo por:
 *
 *  val Poppins = FontFamily(
 *      Font(R.font.poppins_regular, FontWeight.Normal),
 *      Font(R.font.poppins_medium, FontWeight.Medium),
 *      Font(R.font.poppins_semibold, FontWeight.SemiBold),
 *  )
 *  (e importa com.example.application.R, androidx.compose.ui.text.font.Font y FontWeight)
 */
val Poppins: FontFamily = FontFamily.Default