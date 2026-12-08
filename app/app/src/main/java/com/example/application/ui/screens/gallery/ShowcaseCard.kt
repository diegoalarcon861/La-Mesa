package com.example.application.ui.screens.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.ui.components.AppIcons
import com.example.application.ui.components.AuthorAvatar
import com.example.application.ui.theme.AppColors
import com.example.application.ui.theme.GalleryColors
import com.example.application.ui.theme.Poppins
import java.util.Locale

/**
 * Tarjeta grande de la receta abierta (Figma 386:281): foto, categoría, nombre, autor y calificación.
 * Sobre el diseño agrega la descripción, cuánta gente la guardó y los botones para ver la receta completa
 * y guardarla.
 *
 * [heroVisible] oculta la foto grande mientras la misma foto "vuela" desde el mosaico; [onHeroBounds]
 * entrega dónde queda para que la animación sepa a dónde llegar.
 */
@Composable
internal fun ShowcaseCard(
    item: RecipeWithAuthor,
    saved: Boolean,
    heroVisible: Boolean,
    onHeroBounds: (Rect) -> Unit,
    onOpenFullRecipe: () -> Unit,
    onToggleSaved: () -> Unit,
    onOpenAuthor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recipe = item.recipe
    val shape = RoundedCornerShape(15.dp)

    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                // La tarjeta del diseño es 14 dp más ancha que el muro de abajo
                .bleedHorizontally(14.dp)
                .shadow(4.dp, shape)
                .clip(shape)
                .background(GalleryColors.card)
                .padding(15.dp)
        ) {
            // Foto grande (370 x 295 en el diseño)
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(370f / 295f)
                    .onGloballyPositioned { onHeroBounds(it.boundsInRoot()) }
                    .graphicsLayer { alpha = if (heroVisible) 1f else 0f }
                    .clip(RoundedCornerShape(25.dp))
            ) {
                GalleryImage(recipe.image, Modifier.fillMaxSize())
            }

            Column(Modifier.padding(horizontal = 2.dp)) {
                Spacer(Modifier.height(14.dp))
                if (recipe.category.isNotBlank()) {
                    Text(
                        text = recipe.category.trim().uppercase(),
                        color = AppColors.secondary,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        letterSpacing = 1.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    text = recipe.title,
                    color = GalleryColors.cream,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 30.sp,
                    lineHeight = 35.sp,
                    letterSpacing = 0.3.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(10.dp))
                AuthorAndRating(item, onOpenAuthor)

                if (recipe.description.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = recipe.description.trim(),
                        color = GalleryColors.cream.copy(alpha = 0.78f),
                        fontFamily = Poppins,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        letterSpacing = 0.1.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(14.dp))
                SavesLine(recipe.savesCount)

                Spacer(Modifier.height(16.dp))
                Actions(saved, onOpenFullRecipe, onToggleSaved)
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun AuthorAndRating(item: RecipeWithAuthor, onOpenAuthor: () -> Unit) {
    val recipe = item.recipe
    Row(verticalAlignment = Alignment.CenterVertically) {
        // Autor: abre su perfil
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClickLabel = "Ver perfil", onClick = onOpenAuthor)
                .heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuthorAvatar(name = item.author.name, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(13.dp))
            Text(
                text = item.author.name,
                color = GalleryColors.cream,
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                letterSpacing = 0.15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(12.dp))
        if (recipe.ratingCount > 0) {
            Icon(AppIcons.Star, contentDescription = "Calificación", tint = AppColors.secondary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = String.format(Locale.US, "%.1f", recipe.rating),
                color = GalleryColors.cream,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                letterSpacing = 0.15.sp,
                maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "(${compactCount(recipe.ratingCount)})",
                color = GalleryColors.cream.copy(alpha = 0.55f),
                fontFamily = Poppins,
                fontSize = 12.sp,
                maxLines = 1
            )
        } else {
            Text(
                text = "Sin calificar",
                color = GalleryColors.cream.copy(alpha = 0.55f),
                fontFamily = Poppins,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SavesLine(savesCount: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(AppIcons.People, contentDescription = null, tint = GalleryColors.cream.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (savesCount == 1) "1 persona la guardó" else "${compactCount(savesCount)} personas la guardaron",
            color = GalleryColors.cream.copy(alpha = 0.7f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun Actions(saved: Boolean, onOpenFullRecipe: () -> Unit, onToggleSaved: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onOpenFullRecipe,
            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.primary,
                contentColor = AppColors.onPrimary
            )
        ) {
            Text(
                text = "Ver receta completa",
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (saved) AppColors.secondary else Color.White.copy(alpha = 0.1f))
                .clickable(role = Role.Button, onClick = onToggleSaved)
                .semantics { contentDescription = if (saved) "Quitar de guardadas" else "Guardar receta" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (saved) AppIcons.Check else AppIcons.Add,
                contentDescription = null,
                tint = if (saved) GalleryColors.background else GalleryColors.cream,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

/** Hace que el contenido sea [amount] más ancho que el espacio que le da el muro, a cada lado. */
private fun Modifier.bleedHorizontally(amount: Dp): Modifier = layout { measurable, constraints ->
    val extra = amount.roundToPx()
    val width = constraints.maxWidth + extra * 2
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra, 0) }
}

/** 950 -> "950", 3210 -> "3.2K", 3000 -> "3K", 1_200_000 -> "1.2M". */
internal fun compactCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000f).replace(".0M", "M")
    count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000f).replace(".0K", "K")
    else -> count.toString()
}