package com.example.application.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.application.data.local.dao.RecipeDao
import com.example.application.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RecipeDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: RecipeDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.recipeDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    private fun recipe(title: String, userId: Int = 1) =
        RecipeEntity(idUser = userId, title = title, description = "d", category = "c", image = "i")

    @Test
    fun getAllReturnsNewestFirst() = runTest {
        dao.insert(recipe("Primera"))
        dao.insert(recipe("Segunda"))
        dao.insert(recipe("Tercera"))

        assertEquals(listOf("Tercera", "Segunda", "Primera"), dao.getAll().map { it.title })
    }

    @Test
    fun observeAllMatchesGetAll() = runTest {
        dao.insertAll(listOf(recipe("A"), recipe("B")))

        assertEquals(dao.getAll(), dao.observeAll().first())
    }

    @Test
    fun findByUserFiltersByAuthor() = runTest {
        dao.insert(recipe("De uno", userId = 1))
        dao.insert(recipe("De dos", userId = 2))

        assertEquals(listOf("De dos"), dao.findByUser(2).map { it.title })
    }

    @Test
    fun updateAndDelete() = runTest {
        val id = dao.insert(recipe("Original")).toInt()
        val stored = dao.findById(id)!!

        dao.update(stored.copy(title = "Editada"))
        assertEquals("Editada", dao.findById(id)?.title)

        dao.delete(dao.findById(id)!!)
        assertNull(dao.findById(id))
    }

    @Test
    fun newRecipeStartsWithoutRatingsOrSaves() = runTest {
        val id = dao.insert(recipe("Nueva")).toInt()

        val stored = dao.findById(id)!!

        assertEquals(0f, stored.rating, 0f)
        assertEquals(0, stored.ratingCount)
        assertEquals(0, stored.savesCount)
    }

    @Test
    fun ratingAndCountersArePersisted() = runTest {
        val id = dao.insert(recipe("Con datos").copy(rating = 4.5f, ratingCount = 12, savesCount = 30)).toInt()

        val stored = dao.findById(id)!!

        assertEquals(4.5f, stored.rating, 0f)
        assertEquals(12, stored.ratingCount)
        assertEquals(30, stored.savesCount)
    }

    @Test
    fun changeSavesAddsAndNeverGoesBelowZero() = runTest {
        val id = dao.insert(recipe("Guardable").copy(savesCount = 1)).toInt()

        dao.changeSaves(id, 2)
        assertEquals(3, dao.findById(id)?.savesCount)

        dao.changeSaves(id, -10)
        assertEquals(0, dao.findById(id)?.savesCount)
    }
}