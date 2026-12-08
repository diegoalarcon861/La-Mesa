package com.example.application.ui.screens.home

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.ui.components.AppIcons
import com.example.application.ui.components.AppSearchBar
import com.example.application.ui.theme.AppColors
import com.example.application.ui.theme.HomeColors
import com.example.application.ui.theme.Poppins

/** Encabezado negro del Home: menú, bienvenida, notificaciones, frase, buscador y el plato de la esquina. */
@Composable
internal fun HomeHeader(
    s: Float,
    contentMax: Dp,
    pad: Dp,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(HomeColors.header)
    ) {
        HeroPlate(s)

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .widthIn(max = contentMax)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = pad, end = pad, top = 22.dp, bottom = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircleIconButton(AppIcons.Menu, "Abrir menú", onOpenMenu)
                    Text(
                        text = "Bienvenido",
                        modifier = Modifier.weight(1f),
                        color = HomeColors.cream,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 25.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    CircleIconButton(AppIcons.Notifications, "Notificaciones", onOpenNotifications)
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    text = "¿Buscas cocinar\nalgo nuevo?",
                    color = HomeColors.cream,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    lineHeight = 37.5.sp
                )

                Spacer(Modifier.height(21.dp))
                AppSearchBar(query, onQueryChange, onOpenMenu)
            }
        }
    }
}

/**
 * Plato de la esquina derecha. `img_principal.png` es el encabezado de Figma (412 x 290, exportado a 2x)
 * solo con el plato sobre fondo transparente. Se busca por nombre para que, si el archivo aún no está en
 * res/drawable, el encabezado se vea igual pero sin el plato en lugar de impedir compilar.
 */
@SuppressLint("DiscouragedApi")
@Composable
private fun BoxScope.HeroPlate(s: Float) {
    val context = LocalContext.current
    val res = remember {
        context.resources.getIdentifier("img_principal", "drawable", context.packageName)
    }
    if (res == 0) return

    Image(
        painter = painterResource(res),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .size(width = 412.dp * s, height = 290.dp * s)
    )
}

@Composable
private fun CircleIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(HomeColors.cream)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = HomeColors.header, modifier = Modifier.size(28.dp))
    }
}