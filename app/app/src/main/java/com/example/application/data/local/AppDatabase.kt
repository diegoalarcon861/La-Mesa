package com.example.application.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.application.data.local.dao.RecipeDao
import com.example.application.data.local.dao.UserDao
import com.example.application.data.local.entity.RecipeEntity
import com.example.application.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, RecipeEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun recipeDao(): RecipeDao

    companion object {
        const val NAME = "recetas_social_database"

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .addMigrations(MIGRATION_2_3)
                // Solo para versiones sin ruta de migración (por ejemplo la 1).
                .fallbackToDestructiveMigration(true)
                .build()
    }
}