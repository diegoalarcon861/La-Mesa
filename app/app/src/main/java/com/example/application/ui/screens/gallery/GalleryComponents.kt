package com.example.application.ui.screens.gallery

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.R
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.ui.components.AppIcons
import com.example.application.ui.components.RecipeImage
import com.example.application.ui.theme.AppColors
import com.example.application.ui.theme.GalleryColors
import com.example.application.ui.theme.HomeColors
import com.example.application.ui.theme.Poppins
import java.util.Locale

/** Título "Cocina algo nuevo", contador y filtro de categorías. */
@Composable
internal fun GalleryHeader(
    count: Int,
    categories: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 12.dp, bottom = 14.dp)
    ) {
        Text(
            text = "Cocina algo nuevo",
            color = GalleryColors.title,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp,
            lineHeight = 35.sp,
            letterSpacing = 0.3.sp
        )
        Text(
            text = if (count == 1) "1 platillo para inspirarte" else "$count platillos para inspirarte",
            color = GalleryColors.title.copy(alpha = 0.35f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            letterSpacing = 0.2.sp
        )

        // Filtro por categoría (solo si hay más de una)
        if (categories.size > 1) {
            Spacer(Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "all") {
                    CategoryChip("Todo", selected == null) { onSelect(null) }
                }
                items(categories, key = { it }) { category ->
                    CategoryChip(category, selected == category) { onSelect(category) }
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(CircleShape)
            .background(if (isSelected) AppColors.secondary else Color.White.copy(alpha = 0.08f))
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) GalleryColors.background else GalleryColors.cream.copy(alpha = 0.85f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            maxLines = 1
        )
    }
}

/** Guarda dónde está el mosaico sin provocar recomposiciones al hacer scroll. */
private class TileBounds {
    var rect: Rect = Rect.Zero
}

/**
 * Mosaico del muro: foto de la receta, con nombre, autor y calificación sobre un degradado.
 * Al tocarlo entrega su posición en pantalla ([onClick]) para que la ficha se expanda desde ahí.
 */
@Composable
internal fun GalleryTile(item: RecipeWithAuthor, onClick: (Rect) -> Unit) {
    val recipe = item.recipe
    val bounds = remember { TileBounds() }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "tilePress")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f / tileRatioFor(recipe.id))
            .onGloballyPositioned { bounds.rect = it.boundsInRoot() }
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                role = Role.Button,
                onClickLabel = "Ver receta",
                onClick = { onClick(bounds.rect) }
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "${recipe.title}, por ${item.author.name}"
            }
    ) {
        GalleryImage(recipe.image, Modifier.fillMaxSize())

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
                .padding(start = 12.dp, end = 12.dp, top = 30.dp, bottom = 10.dp)
        ) {
            Text(
                text = recipe.title,
                color = GalleryColors.cream,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.author.name,
                    modifier = Modifier.weight(1f),
                    color = GalleryColors.cream.copy(alpha = 0.7f),
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Solo si ya hay calificaciones (datos reales de Room)
                if (recipe.ratingCount > 0) {
                    Spacer(Modifier.width(6.dp))
                    Icon(AppIcons.Star, contentDescription = "Calificación", tint = HomeColors.star, modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", recipe.rating),
                        color = GalleryColors.cream,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** Foto del platillo. En el preview de Android Studio Coil no carga, así que ahí se usa el drawable directo. */
@Composable
internal fun GalleryImage(image: String, modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current) {
        Image(
            painter = painterResource(previewDrawable(image)),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        RecipeImage(image = image, modifier = modifier)
    }
}

private fun previewDrawable(key: String): Int = when (key) {
    "stock_salad" -> R.drawable.stock_salad
    "stock_bread" -> R.drawable.stock_bread
    "stock_tart" -> R.drawable.stock_tart
    "stock_pasta" -> R.drawable.stock_pasta
    "stock_tacos" -> R.drawable.stock_tacos
    "stock_soup" -> R.drawable.stock_soup
    "stock_salmon" -> R.drawable.stock_salmon
    "stock_bowl" -> R.drawable.stock_bowl
    else -> R.drawable.img_ex
}