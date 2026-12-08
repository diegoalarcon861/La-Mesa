package com.example.application.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.application.data.local.dao.UserDao
import com.example.application.data.local.entity.UserEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UserDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: UserDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.userDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    private fun user(name: String, email: String) =
        UserEntity(name = name, email = email, password = "pwd", descrip = "", image = "")

    @Test
    fun insertAndFindByEmail() = runTest {
        dao.insert(user("Ana", "ana@test.com"))

        val result = dao.findByEmail("ana@test.com")

        assertNotNull("La consulta no debe ser null", result)
        assertEquals("Ana", result?.name)
        assertEquals("ana@test.com", result?.email)
    }

    @Test
    fun findByEmailReturnsNullWhenMissing() = runTest {
        assertNull(dao.findByEmail("nadie@test.com"))
    }

    @Test
    fun insertAllStoresEveryUser() = runTest {
        dao.insertAll(listOf(user("A", "a@t.com"), user("B", "b@t.com")))

        assertNotNull(dao.findByEmail("a@t.com"))
        assertNotNull(dao.findByEmail("b@t.com"))
        assertEquals(2, dao.count())
    }

    @Test
    fun deleteRemovesUser() = runTest {
        dao.insert(user("X", "x@t.com"))
        val stored = dao.findByEmail("x@t.com")!!

        dao.delete(stored)

        assertNull("Tras eliminar, la consulta debe retornar null", dao.findByEmail("x@t.com"))
    }

    @Test
    fun updatePersistsChanges() = runTest {
        dao.insert(user("Ana", "ana@test.com"))
        val stored = dao.findByEmail("ana@test.com")!!

        dao.update(stored.copy(name = "Ana Maria"))

        assertEquals("Ana Maria", dao.findById(stored.idUser)?.name)
    }

    @Test
    fun observeAllEmitsStoredUsers() = runTest {
        dao.insertAll(listOf(user("A", "a@t.com"), user("B", "b@t.com")))

        val emitted = dao.observeAll().first()

        assertEquals(listOf("A", "B"), emitted.map { it.name })
    }
}
