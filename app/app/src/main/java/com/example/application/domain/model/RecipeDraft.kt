package com.example.application.domain.model

private const val DEFAULT_CATEGORY = "General"

/** Datos que el usuario captura en el formulario de receta (crear o editar). */
data class RecipeDraft(
    val title: String,
    val description: String,
    val category: String,
    val image: String,
) {
    /** Una receta solo se puede publicar con título y descripción. */
    val isPublishable: Boolean
        get() = title.isNotBlank() && description.isNotBlank()

    /** Aplica recortes y valores por defecto antes de guardar una receta nueva. */
    fun normalizedForCreation(): RecipeDraft = copy(
        title = title.trim(),
        description = description.trim(),
        category = category.ifBlank { DEFAULT_CATEGORY },
        image = image.ifBlank { PLACEHOLDER_IMAGE },
    )
}

/** Devuelve la receta actualizada con el borrador; categoría e imagen vacías conservan el valor actual. */
fun Recipe.updatedWith(draft: RecipeDraft): Recipe = copy(
    title = draft.title.trim(),
    description = draft.description.trim(),
    category = draft.category.ifBlank { category },
    image = draft.image.ifBlank { image },
)
