package com.example.application.data.seed

import com.example.application.data.local.entity.RecipeEntity
import com.example.application.data.local.entity.UserEntity

/** Calificación y contadores de demostración de una receta de ejemplo. */
internal data class SeedStats(val rating: Float, val ratingCount: Int, val savesCount: Int)

/** Datos de demostración que se cargan la primera vez que se abre la app. */
internal object SeedData {

    val users: List<UserEntity> = listOf(
        UserEntity(name = "Valeria Chef", email = "valeria@demo.com", password = "123456", descrip = "Recetas faciles y saludables", image = "img_ex"),
        UserEntity(name = "Martin Pan", email = "martin@demo.com", password = "123456", descrip = "Panaderia artesanal", image = "img2_ex"),
        UserEntity(name = "Sofia Dulce", email = "sofia@demo.com", password = "123456", descrip = "Postres caseros", image = "img_ex"),
    )

    /** Imagen que debe tener cada receta de demostración, indexada por título. */
    val imageByTitle: Map<String, String> = mapOf(
        "Ensalada tibia de quinoa" to "stock_salad",
        "Pan de masa madre" to "stock_bread",
        "Tarta de limon" to "stock_tart",
        "Pasta con pesto casero" to "stock_pasta",
        "Tacos de pollo crujiente" to "stock_tacos",
        "Sopa cremosa de calabaza" to "stock_soup",
        "Salmon al horno con verduras" to "stock_salmon",
        "Bowl de frutas y yogurt" to "stock_bowl",
    )

    /** Calificación y guardados de cada receta de demostración, indexados por título (valores distintos). */
    val statsByTitle: Map<String, SeedStats> = mapOf(
        "Ensalada tibia de quinoa" to SeedStats(rating = 4.6f, ratingCount = 312, savesCount = 1840),
        "Pan de masa madre" to SeedStats(rating = 4.8f, ratingCount = 540, savesCount = 3210),
        "Tarta de limon" to SeedStats(rating = 4.3f, ratingCount = 187, savesCount = 926),
        "Pasta con pesto casero" to SeedStats(rating = 4.5f, ratingCount = 421, savesCount = 2475),
        "Tacos de pollo crujiente" to SeedStats(rating = 4.7f, ratingCount = 633, savesCount = 4120),
        "Sopa cremosa de calabaza" to SeedStats(rating = 4.2f, ratingCount = 96, savesCount = 384),
        "Salmon al horno con verduras" to SeedStats(rating = 4.9f, ratingCount = 718, savesCount = 5390),
        "Bowl de frutas y yogurt" to SeedStats(rating = 4.0f, ratingCount = 64, savesCount = 215),
    )

    /** Recetas de demostración repartidas entre los primeros tres usuarios ya guardados. */
    fun recipesFor(savedUsers: List<UserEntity>): List<RecipeEntity> {
        if (savedUsers.isEmpty()) return emptyList()

        val a = savedUsers[0].idUser
        val b = savedUsers.getOrNull(1)?.idUser ?: a
        val c = savedUsers.getOrNull(2)?.idUser ?: a

        return listOf(
            RecipeEntity(idUser = a, title = "Ensalada tibia de quinoa", description = "Lista en 20 minutos con verduras salteadas.", category = "Saludable", image = "stock_salad"),
            RecipeEntity(idUser = b, title = "Pan de masa madre", description = "Fermentacion lenta con corteza crujiente.", category = "Panaderia", image = "stock_bread"),
            RecipeEntity(idUser = c, title = "Tarta de limon", description = "Base crocante y crema citrica equilibrada.", category = "Postres", image = "stock_tart"),
            RecipeEntity(idUser = a, title = "Pasta con pesto casero", description = "Salsa fresca con albahaca y nueces.", category = "Almuerzo", image = "stock_pasta"),
            RecipeEntity(idUser = b, title = "Tacos de pollo crujiente", description = "Tortillas calientes, salsa fresca y pollo especiado.", category = "Cenas", image = "stock_tacos"),
            RecipeEntity(idUser = c, title = "Sopa cremosa de calabaza", description = "Suave, reconfortante y con semillas tostadas.", category = "Sopas", image = "stock_soup"),
            RecipeEntity(idUser = a, title = "Salmon al horno con verduras", description = "Plato completo con glaseado de limon y eneldo.", category = "Cena ligera", image = "stock_salmon"),
            RecipeEntity(idUser = b, title = "Bowl de frutas y yogurt", description = "Desayuno fresco con granola y miel.", category = "Desayuno", image = "stock_bowl"),
        ).map { recipe ->
            statsByTitle[recipe.title]?.let {
                recipe.copy(rating = it.rating, ratingCount = it.ratingCount, savesCount = it.savesCount)
            } ?: recipe
        }
    }
}