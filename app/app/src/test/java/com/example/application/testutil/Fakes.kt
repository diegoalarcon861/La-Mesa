package com.example.application.testutil

import com.example.application.domain.model.NewUser
import com.example.application.domain.model.Recipe
import com.example.application.domain.model.RecipeDraft
import com.example.application.domain.model.RecipeId
import com.example.application.domain.model.RecipeWithAuthor
import com.example.application.domain.model.User
import com.example.application.domain.model.UserId
import com.example.application.domain.repository.AppBootstrap
import com.example.application.domain.repository.RecipeRepository
import com.example.application.domain.repository.SessionRepository
import com.example.application.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

fun testUser(id: Int = 1, name: String = "Ana", email: String = "ana@test.com") =
    User(id = id, name = name, email = email, bio = "bio", avatar = "img_ex")

fun testRecipe(id: Int = 1, authorId: Int = 1, title: String = "Receta $id") =
    Recipe(id = id, authorId = authorId, title = title, description = "Descripcion $id", category = "General", image = "img_ex")

class FakeUserRepository(initial: List<Pair<User, String>> = emptyList()) : UserRepository {

    private val users = MutableStateFlow(initial)

    override fun observeUsers(): Flow<List<User>> = users.map { list -> list.map { it.first } }

    override suspend fun getById(id: UserId): User? = users.value.firstOrNull { it.first.id == id }?.first

    override suspend fun authenticate(email: String, password: String): User? =
        users.value.firstOrNull { it.first.email == email && it.second == password }?.first

    override suspend fun emailExists(email: String): Boolean = users.value.any { it.first.email == email }

    override suspend fun register(newUser: NewUser): User {
        val id = (users.value.maxOfOrNull { it.first.id } ?: 0) + 1
        val user = User(id = id, name = newUser.name, email = newUser.email, bio = newUser.bio, avatar = newUser.avatar)
        users.value = users.value + (user to newUser.password)
        return user
    }

    override suspend fun updateProfile(id: UserId, name: String, bio: String): Boolean {
        val current = users.value.firstOrNull { it.first.id == id } ?: return false
        val updated = current.first.copy(name = name, bio = bio)
        users.value = users.value.map { if (it.first.id == id) updated to it.second else it }
        return true
    }
}

class FakeRecipeRepository(
    initial: List<RecipeWithAuthor> = emptyList(),
    private val author: User = testUser(),
) : RecipeRepository {

    private val recipes = MutableStateFlow(initial)

    override fun observeRecipes(): Flow<List<RecipeWithAuthor>> = recipes

    override suspend fun getById(id: RecipeId): Recipe? = recipes.value.firstOrNull { it.recipe.id == id }?.recipe

    override suspend fun create(authorId: UserId, draft: RecipeDraft): RecipeId {
        val id = (recipes.value.maxOfOrNull { it.recipe.id } ?: 0) + 1
        val recipe = Recipe(id, authorId, draft.title, draft.description, draft.category, draft.image)
        recipes.value = listOf(RecipeWithAuthor(recipe, author)) + recipes.value
        return id
    }

    override suspend fun update(recipe: Recipe) {
        recipes.value = recipes.value.map { if (it.recipe.id == recipe.id) it.copy(recipe = recipe) else it }
    }

    override suspend fun delete(recipe: Recipe) {
        recipes.value = recipes.value.filterNot { it.recipe.id == recipe.id }
    }

    override suspend fun changeSaves(id: RecipeId, delta: Int) {
        recipes.value = recipes.value.map { item ->
            if (item.recipe.id == id) {
                item.copy(recipe = item.recipe.copy(savesCount = (item.recipe.savesCount + delta).coerceAtLeast(0)))
            } else {
                item
            }
        }
    }
}

class FakeSessionRepository(initialUserId: UserId? = null) : SessionRepository {

    private val _currentUserId = MutableStateFlow(initialUserId)
    override val currentUserId: StateFlow<UserId?> = _currentUserId.asStateFlow()

    override fun signIn(userId: UserId) {
        _currentUserId.value = userId
    }

    override fun signOut() {
        _currentUserId.value = null
    }
}

class FakeBootstrap(private val failure: Exception? = null) : AppBootstrap {
    override suspend fun awaitReady() {
        failure?.let { throw it }
    }
}