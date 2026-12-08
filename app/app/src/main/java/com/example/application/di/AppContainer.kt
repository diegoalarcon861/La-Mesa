package com.example.application.di

import android.content.Context
import com.example.application.data.local.AppDatabase
import com.example.application.data.repository.RecipeRepositoryImpl
import com.example.application.data.repository.UserRepositoryImpl
import com.example.application.data.seed.DatabaseBootstrap
import com.example.application.data.seed.DatabaseSeeder
import com.example.application.data.session.SharedPreferencesSessionRepository
import com.example.application.domain.repository.AppBootstrap
import com.example.application.domain.repository.RecipeRepository
import com.example.application.domain.repository.SessionRepository
import com.example.application.domain.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob


class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val database: AppDatabase by lazy { AppDatabase.create(appContext) }

    val userRepository: UserRepository by lazy {
        UserRepositoryImpl(database.userDao())
    }

    val recipeRepository: RecipeRepository by lazy {
        RecipeRepositoryImpl(database.recipeDao(), database.userDao())
    }

    val sessionRepository: SessionRepository by lazy {
        SharedPreferencesSessionRepository(appContext)
    }

    val bootstrap: AppBootstrap by lazy {
        DatabaseBootstrap(
            seeder = DatabaseSeeder(database.userDao(), database.recipeDao()),
            scope = applicationScope,
        )
    }
}
