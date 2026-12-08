package com.example.application.data.mapper

import com.example.application.data.local.entity.RecipeEntity
import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeDraft
import com.example.application.domain.model.UserId

internal fun RecipeEntity.toDomain(): Recipe = Recipe(
    id = idPost,
    authorId = idUser,
    title = title,
    description = description,
    category = category,
    image = image,
    rating = rating,
    ratingCount = ratingCount,
    savesCount = savesCount,
)

internal fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
    idPost = id,
    idUser = authorId,
    title = title,
    description = description,
    category = category,
    image = image,
    rating = rating,
    ratingCount = ratingCount,
    savesCount = savesCount,
)

internal fun RecipeDraft.toEntity(authorId: UserId): RecipeEntity = RecipeEntity(
    idUser = authorId,
    title = title,
    description = description,
    category = category,
    image = image,
)