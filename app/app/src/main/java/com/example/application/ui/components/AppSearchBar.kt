package com.example.application.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.ui.theme.AppColors
import com.example.application.ui.theme.HomeColors

/**
 * Barra de búsqueda blanca del diseño (Home y ficha de receta). A la izquierda un botón de menú
 * ([onLeadingClick]) y a la derecha una lupa que se convierte en "borrar" cuando hay texto.
 */
@Composable
internal fun AppSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onLeadingClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "¿Qué quieres buscar?",
) {
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(28.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(Color.White)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onLeadingClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(AppIcons.Menu, contentDescription = "Abrir menú", tint = HomeColors.muted, modifier = Modifier.size(24.dp))
        }

        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(fontSize = 16.sp, color = Color(0xFF1D1B20)),
            cursorBrush = SolidColor(AppColors.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
                .semantics { contentDescription = "Buscar recetas" },
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(placeholder, color = HomeColors.muted, fontSize = 16.sp, maxLines = 1)
                    }
                    inner()
                }
            }
        )

        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button) {
                    if (query.isNotEmpty()) onQueryChange("") else focusManager.clearFocus()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (query.isNotEmpty()) AppIcons.Close else AppIcons.Search,
                contentDescription = if (query.isNotEmpty()) "Borrar búsqueda" else "Buscar",
                tint = HomeColors.muted,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}