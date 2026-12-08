package com.example.application.ui.screens.home


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.application.R
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.ui.components.AppIcons
import com.example.application.ui.components.RecipeImage
import com.example.application.ui.theme.AppColors
import com.example.application.ui.theme.HomeColors
import com.example.application.ui.theme.Poppins
import java.util.Locale

/** Centra el contenido con un ancho máximo (tablets y pantallas anchas). */
@Composable
internal fun Centered(maxWidth: Dp, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxWidth()) { content() }
    }
}

@Composable
internal fun SectionTitle(text: String, size: TextUnit) {
    Text(
        text = text,
        color = Color.Black,
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = size,
        lineHeight = 27.sp,
        letterSpacing = 0.1.sp
    )
}

/** "Botones conjuntos": cuatro pastillas mostaza que se reparten todo el ancho. */
@Composable
internal fun FilterChips(
    selected: HomeFilter?,
    onSelect: (HomeFilter?) -> Unit,
    onOpenGallery: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HomeFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            val pillModifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(CircleShape)
                .background(if (isSelected) AppColors.primary else AppColors.secondary)
            val pill = if (filter == HomeFilter.Gallery) {
                pillModifier.clickable(role = Role.Button, onClick = onOpenGallery)
            } else {
                pillModifier.selectable(
                    selected = isSelected,
                    role = Role.RadioButton,
                    onClick = { onSelect(if (isSelected) null else filter) }
                )
            }
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Box(pill, contentAlignment = Alignment.Center) {
                    Text(
                        text = filter.label,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun InspireCard(recipe: RecipeWithAuthor, s: Float, onOpen: () -> Unit) {
    Box(
        Modifier
            .size(width = 170.dp * s, height = 200.dp * s)
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onOpen)
            .semantics { contentDescription = recipe.recipe.title }
    ) {
        DishImage(recipe.recipe.image, Modifier.fillMaxSize())
    }
}

@Composable
internal fun SeeMoreCard(s: Float, onClick: () -> Unit) {
    Box(
        Modifier
            .size(width = 170.dp * s, height = 200.dp * s)
            .clip(RoundedCornerShape(20.dp))
            .background(HomeColors.header)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(AppColors.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(AppIcons.ArrowForward, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Ver más",
                color = HomeColors.cream,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
        }
    }
}

/** Tarjeta de la lista "Favoritos de muchos". Calificación y guardados vienen de la receta guardada en Room. */
@Composable
internal fun RecipeRowCard(
    item: RecipeWithAuthor,
    saved: Boolean,
    s: Float,
    onOpen: () -> Unit,
    onToggleSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recipe = item.recipe
    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier = modifier
            .heightIn(min = 112.dp * s)
            .height(IntrinsicSize.Min)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(Color.White)
            .clickable(role = Role.Button, onClick = onOpen)
    ) {
        // Panel oscuro con la foto circular
        Box(
            Modifier
                .width(126.dp * s)
                .fillMaxHeight()
                .background(HomeColors.panel, RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp)),
            contentAlignment = Alignment.Center
        ) {
            DishImage(
                image = recipe.image,
                modifier = Modifier
                    .size(90.dp * s)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 10.dp, end = 19.dp, top = 10.dp, bottom = 11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = recipe.title,
                    color = Color.Black,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.1.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.author.name,
                    color = Color.Black.copy(alpha = 0.8f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    letterSpacing = 0.1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                Modifier.fillMaxWidth().padding(end = 19.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    AppIcons.Star,
                    contentDescription = "Calificación",
                    tint = HomeColors.star,
                    modifier = Modifier.padding(start = 4.dp).size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                StatText(ratingText(recipe.rating, recipe.ratingCount))
                Spacer(Modifier.width(28.dp))
                Icon(
                    AppIcons.People,
                    contentDescription = "Personas que la guardaron",
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(5.dp))
                StatText(formatCount(recipe.savesCount))
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.primary)
                        .clickable(role = Role.Button, onClick = onToggleSaved),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (saved) AppIcons.Check else AppIcons.Add,
                        contentDescription = if (saved) "Quitar de guardadas" else "Guardar receta",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatText(text: String) {
    Text(
        text = text,
        color = Color.Black,
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        letterSpacing = 0.1.sp,
        maxLines = 1
    )
}

/** "4.3"; si todavía nadie la calificó se muestra un guion en lugar de un 0.0 engañoso. */
internal fun ratingText(rating: Float, ratingCount: Int): String =
    if (ratingCount > 0) String.format(Locale.US, "%.1f", rating) else "–"

/** 950 -> "950", 3210 -> "3.2K", 3000 -> "3K", 1_200_000 -> "1.2M". */
internal fun formatCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000f).replace(".0M", "M")
    count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000f).replace(".0K", "K")
    else -> count.toString()
}

/** Foto del platillo. En el preview de Android Studio Coil no carga, así que ahí se usa el drawable directo. */
@Composable
internal fun DishImage(image: String, modifier: Modifier = Modifier) {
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