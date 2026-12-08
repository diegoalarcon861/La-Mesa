package com.example.application.ui.screens.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.R
import com.example.application.ui.theme.AppColors
import com.example.application.ui.theme.AppTheme
import com.example.application.ui.theme.Poppins
import com.example.application.ui.theme.WelcomeColors

/**
 * Pantalla de bienvenida, fiel al diseño de Figma (node 152:375, frame de 412 x 917).
 *
 * - Teléfono vertical: taza arriba, título, descripción y botón "Continuar" pegado abajo.
 * - Horizontal / pantallas anchas: dos paneles (taza a la izquierda, textos y botón a la derecha).
 * - Las medidas escalan con el tamaño de pantalla y el contenido hace scroll si no cabe.
 *
 * [onStart] es el botón "Continuar". [onLogin] es el enlace "Inicia sesión" para quien ya tiene cuenta
 * (no está en el diseño; se conserva para no perder ese camino. Si no lo quieres, borra `LoginLink`).
 */
@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WelcomeColors.backgroundTop, WelcomeColors.backgroundBottom)
                )
            )
    ) {
        val w = maxWidth
        val h = maxHeight

        if (w > h) {
            WelcomeTwoPane(
                s = (h.value / 560f).coerceIn(0.75f, 1.2f),
                onStart = onStart,
                onLogin = onLogin
            )
        } else {
            WelcomePortrait(
                s = minOf(w.value / 412f, h.value / 917f).coerceIn(0.75f, 1.25f),
                w = w,
                h = h,
                onStart = onStart,
                onLogin = onLogin
            )
        }
    }
}

// ------------------------------------------------------------------------------------------------
// Diseños
// ------------------------------------------------------------------------------------------------

@Composable
private fun BoxScope.WelcomePortrait(
    s: Float,
    w: Dp,
    h: Dp,
    onStart: () -> Unit,
    onLogin: () -> Unit,
) {
    // En Figma la imagen es un cuadrado del ancho de la pantalla (412 x 412)
    val imageSize = minOf(w, h * 0.449f, 560.dp)
    // Alto que ocupa el grupo inferior (enlace + botón + margen) para que el scroll nunca quede debajo
    val bottomReserve = (31.dp + 64.dp) * s + 8.dp + 48.dp + 12.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomReserve),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(h * 0.05f))
        WelcomeImage(Modifier.size(imageSize))
        Spacer(Modifier.height(23.dp * s))
        WelcomeTitle(s)
        Spacer(Modifier.height(7.dp * s))
        WelcomeSubtitle(s)
    }

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(horizontal = 29.dp)
            .padding(bottom = 31.dp * s),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LoginLink(onLogin)
        Spacer(Modifier.height(8.dp))
        ContinueButton(
            onClick = onStart,
            s = s,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        )
    }
}

@Composable
private fun WelcomeTwoPane(
    s: Float,
    onStart: () -> Unit,
    onLogin: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            WelcomeImage(
                Modifier
                    .fillMaxHeight(0.92f)
                    .aspectRatio(1f)
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WelcomeTitle(s)
                Spacer(Modifier.height(8.dp * s))
                WelcomeSubtitle(s)
                Spacer(Modifier.height(16.dp * s))
                LoginLink(onLogin)
                Spacer(Modifier.height(8.dp))
                ContinueButton(
                    onClick = onStart,
                    s = s,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                )
            }
        }
    }
}

// ------------------------------------------------------------------------------------------------
// Piezas
// ------------------------------------------------------------------------------------------------

@Composable
private fun WelcomeImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.taza_cafe),
        contentDescription = null,   // decorativa
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun WelcomeTitle(s: Float) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = AppColors.secondary)) { append("Conoce") }   // #E9C46A
            append(", ")
            withStyle(SpanStyle(color = AppColors.primary)) { append("comparte") }    // #E76F51
            append("\ny demuestra tus habilidades")
        },
        color = WelcomeColors.title,
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = (35f * s).sp,
        lineHeight = (50f * s).sp,
        letterSpacing = 0.35.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 377.dp * s)
            .padding(horizontal = 12.dp)
    )
}

@Composable
private fun WelcomeSubtitle(s: Float) {
    Text(
        text = "Una comunidad hecha para compartir lo que más nos apasiona hacer",
        color = WelcomeColors.subtitle,
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = (15f * s).sp,
        lineHeight = (25f * s).sp,
        letterSpacing = 0.15.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 290.dp * s)
            .padding(horizontal = 12.dp)
    )
}

@Composable
private fun ContinueButton(
    onClick: () -> Unit,
    s: Float,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 64.dp * s),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.primary,
            contentColor = AppColors.onPrimary
        )
    ) {
        Text(
            text = "Continuar",
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = (25f * s).sp,
            letterSpacing = 0.25.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun LoginLink(onLogin: () -> Unit) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = WelcomeColors.hint)) { append("¿Ya tienes una cuenta? ") }
            withStyle(SpanStyle(color = AppColors.primary, fontWeight = FontWeight.SemiBold)) {
                append("Inicia sesión")
            }
        },
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        letterSpacing = 0.15.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onLogin)
            .heightIn(min = 48.dp)
            .wrapContentHeight(Alignment.CenterVertically)
            .padding(horizontal = 12.dp)
    )
}

// ------------------------------------------------------------------------------------------------
// Preview (móvil vertical)
// ------------------------------------------------------------------------------------------------

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    AppTheme { WelcomeScreen(onStart = {}, onLogin = {}) }
}