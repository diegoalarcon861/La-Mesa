package com.example.application.domain.notification

import com.example.application.domain.model.AppNotification
import com.example.application.domain.model.NotificationKind
import com.example.application.domain.model.RecipeWithAuthor

fun buildNotifications(recipes: List<RecipeWithAuthor>): List<AppNotification> {
    val first = recipes.getOrNull(0)
    val second = recipes.getOrNull(1)
    val third = recipes.getOrNull(2)

    return listOf(
        AppNotification(
            id = 1,
            kind = NotificationKind.Comment,
            title = "Nuevo comentario",
            message = "${first?.author?.name ?: "Una cocinera"} comento en ${first?.recipe?.title ?: "tu receta"}: \"Se ve increible\".",
            timeLabel = "hace 5 min",
            recipeId = first?.recipe?.id,
        ),
        AppNotification(
            id = 2,
            kind = NotificationKind.Publication,
            title = "Nueva receta publicada",
            message = "${second?.author?.name ?: "Martin"} publico ${second?.recipe?.title ?: "una receta nueva"}.",
            timeLabel = "hace 22 min",
            recipeId = second?.recipe?.id,
        ),
        AppNotification(
            id = 3,
            kind = NotificationKind.Saved,
            title = "Guardaron tu receta",
            message = "${third?.author?.name ?: "Sofia"} guardo ${third?.recipe?.title ?: "una de tus recetas"} para cocinarla despues.",
            timeLabel = "hace 1 h",
            recipeId = third?.recipe?.id,
        ),
        AppNotification(
            id = 4,
            kind = NotificationKind.Trending,
            title = "Receta en tendencia",
            message = "${first?.recipe?.title ?: "Tu ultima receta"} esta recibiendo muchas visitas hoy.",
            timeLabel = "hace 3 h",
            recipeId = first?.recipe?.id,
        ),
        AppNotification(
            id = 5,
            kind = NotificationKind.Reminder,
            title = "Hora de cocinar",
            message = "Tienes ingredientes guardados para preparar ${second?.recipe?.title ?: "tu receta favorita"}.",
            timeLabel = "ayer",
            recipeId = second?.recipe?.id,
        ),
    )
}
