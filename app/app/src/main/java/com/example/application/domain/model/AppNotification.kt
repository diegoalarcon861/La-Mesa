package com.example.application.domain.model

enum class NotificationKind(val label: String) {
    Comment("Comentario"),
    Publication("Publicacion"),
    Saved("Guardado"),
    Trending("Tendencia"),
    Reminder("Recordatorio"),
}

data class AppNotification(
    val id: Int,
    val kind: NotificationKind,
    val title: String,
    val message: String,
    val timeLabel: String,
    val recipeId: RecipeId?,
)
