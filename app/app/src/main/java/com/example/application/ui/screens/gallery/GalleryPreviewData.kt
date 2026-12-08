package com.example.application.ui.screens.gallery

import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.User

/** Recetas de EJEMPLO solo para los previews de la galería; la app usa las que están en Room. */
internal fun previewGalleryRecipes(): List<RecipeWithAuthor> {
    val chefs = listOf(
        User(id = 1, name = "Valeria Chef", email = "valeria@demo.com", bio = "Recetas fáciles", avatar = "img_ex"),
        User(id = 2, name = "Martin Pan", email = "martin@demo.com", bio = "Panadería artesanal", avatar = "img_ex"),
        User(id = 3, name = "Sofia Dulce", email = "sofia@demo.com", bio = "Postres caseros", avatar = "img_ex"),
    )

    fun sample(
        id: Int, chef: Int, title: String, description: String, category: String,
        image: String, rating: Float, rated: Int, saves: Int,
    ) = RecipeWithAuthor(
        recipe = Recipe(
            id = id, authorId = chefs[chef].id, title = title, description = description,
            category = category, image = image, rating = rating, ratingCount = rated, savesCount = saves,
        ),
        author = chefs[chef],
    )

    return listOf(
        sample(1, 2, "Tarta de limón", "Base crujiente y crema ácida con un toque de ralladura.", "Postres", "stock_tart", 4.3f, 187, 926),
        sample(2, 0, "Ensalada tibia de quinoa", "Quinoa con verduras asadas y aderezo de limón y mostaza.", "Saludable", "stock_salad", 4.6f, 312, 1840),
        sample(3, 0, "Salmón al horno con verduras y hierbas", "Salmón jugoso con verduras de temporada, listo en una sola charola.", "Cenas", "stock_salmon", 4.9f, 718, 5390),
        sample(4, 1, "Tacos de pollo crujiente", "Pollo empanizado, col morada y salsa de chipotle cremosa.", "Cenas", "stock_tacos", 4.7f, 633, 4120),
        sample(5, 0, "Pasta con pesto casero", "Albahaca fresca, piñones y parmesano sobre pasta al dente.", "Almuerzo", "stock_pasta", 4.5f, 421, 2475),
        sample(6, 2, "Sopa cremosa de calabaza", "Calabaza asada con jengibre y un chorrito de crema.", "Sopas", "stock_soup", 4.2f, 96, 384),
        sample(7, 1, "Pan de masa madre", "Fermentación lenta de 24 horas para una miga abierta.", "Panadería", "stock_bread", 4.8f, 540, 3210),
        sample(8, 2, "Bowl de frutas y yogurt", "Yogurt natural, granola casera y fruta de temporada.", "Desayunos", "stock_bowl", 0f, 0, 215),
    )
}