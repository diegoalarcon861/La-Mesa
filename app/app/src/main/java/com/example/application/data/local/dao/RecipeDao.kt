package com.example.application.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.application.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(recipes: List<RecipeEntity>)

    @Update
    suspend fun update(recipe: RecipeEntity)

    @Delete
    suspend fun delete(recipe: RecipeEntity)

    @Query("SELECT * FROM posts WHERE idPost = :id LIMIT 1")
    suspend fun findById(id: Int): RecipeEntity?

    @Query("SELECT * FROM posts ORDER BY idPost DESC")
    suspend fun getAll(): List<RecipeEntity>

    @Query("SELECT * FROM posts ORDER BY idPost DESC")
    fun observeAll(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM posts WHERE idUser = :userId ORDER BY idPost DESC")
    suspend fun findByUser(userId: Int): List<RecipeEntity>

    /** Suma [delta] (puede ser negativo) al contador de guardados; nunca baja de 0. */
    @Query("UPDATE posts SET savesCount = MAX(savesCount + :delta, 0) WHERE idPost = :id")
    suspend fun changeSaves(id: Int, delta: Int)

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun count(): Int
}