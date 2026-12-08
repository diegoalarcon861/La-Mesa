package com.example.application.domain

import com.example.application.domain.model.NotificationKind
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.notification.buildNotifications
import com.example.application.testutil.testRecipe
import com.example.application.testutil.testUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildNotificationsTest {

    private fun item(id: Int, author: String, title: String) =
        RecipeWithAuthor(testRecipe(id = id, title = title), testUser(id = id, name = author))

    @Test
    fun alwaysBuildsFiveNotificationsInOrder() {
        val kinds = buildNotifications(emptyList()).map { it.kind }

        assertEquals(
            listOf(
                NotificationKind.Comment,
                NotificationKind.Publication,
                NotificationKind.Saved,
                NotificationKind.Trending,
                NotificationKind.Reminder,
            ),
            kinds
        )
    }

    @Test
    fun withoutRecipesUsesFallbackTextAndNoRecipeLink() {
        val notifications = buildNotifications(emptyList())

        assertTrue(notifications.all { it.recipeId == null })
        assertTrue(notifications[0].message.startsWith("Una cocinera comento en tu receta"))
    }

    @Test
    fun linksNotificationsToTheFirstThreeRecipes() {
        val recipes = listOf(
            item(10, "Valeria", "Ensalada"),
            item(20, "Martin", "Pan"),
            item(30, "Sofia", "Tarta"),
        )

        val notifications = buildNotifications(recipes)

        assertEquals(listOf(10, 20, 30, 10, 20), notifications.map { it.recipeId })
        assertTrue(notifications[0].message.contains("Valeria"))
        assertTrue(notifications[1].message.contains("Pan"))
    }
}
