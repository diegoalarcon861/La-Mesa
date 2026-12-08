package com.example.application.ui.components

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.application.R

private val UriSchemes = listOf("content://", "file://", "android.resource://")

/** Muestra la imagen de una receta: un recurso incluido en la app (por clave) o un URI del dispositivo. */
@Composable
fun RecipeImage(
    image: String,
    modifier: Modifier = Modifier,
) {
    val model: Any = when {
        image.isBlank() -> R.drawable.img_ex
        UriSchemes.any { image.startsWith(it) } -> Uri.parse(image)
        else -> drawableFor(image)
    }

    AsyncImage(
        model = model,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Crop,
    )
}

private fun drawableFor(key: String): Int = when (key) {
    "img2_ex" -> R.drawable.img2_ex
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
