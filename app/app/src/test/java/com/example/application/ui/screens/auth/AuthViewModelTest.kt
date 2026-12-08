package com.example.application.ui.screens.auth

import com.example.application.domain.model.NewUser
import com.example.application.testutil.FakeBootstrap
import com.example.application.testutil.FakeSessionRepository
import com.example.application.testutil.FakeUserRepository
import com.example.application.testutil.MainDispatcherRule
import com.example.application.testutil.testUser
import com.example.application.ui.navigation.AppDestination
import com.example.application.ui.navigation.AppNavigator
import com.example.application.ui.shell.Messenger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class Setup(
        persistedUserId: Int? = null,
        bootstrapFailure: Exception? = null,
    ) {
        val users = FakeUserRepository(listOf(testUser(id = 1) to "secreto"))
        val session = FakeSessionRepository(persistedUserId)
        val navigator = AppNavigator(session.currentUserId)
        val messenger = Messenger()
        val viewModel = AuthViewModel(users, session, FakeBootstrap(bootstrapFailure), navigator, messenger)
    }

    @Test
    fun loginWithValidCredentialsSignsInAndGoesHome() = runTest {
        val setup = Setup()

        setup.viewModel.login("ana@test.com", "secreto")

        assertEquals(1, setup.session.currentUserId.value)
        assertEquals(AppDestination.Home, setup.navigator.state.value.destination)
    }

    @Test
    fun loginWithWrongPasswordShowsErrorAndStaysSignedOut() = runTest {
        val setup = Setup()

        setup.viewModel.login("ana@test.com", "incorrecta")

        assertEquals("Credenciales incorrectas", setup.messenger.messages.first())
        assertNull(setup.session.currentUserId.value)
        assertEquals(AppDestination.Welcome, setup.navigator.state.value.destination)
    }

    @Test
    fun loginWithBlankFieldsAsksToCompleteThem() = runTest {
        val setup = Setup()

        setup.viewModel.login("", "")

        assertEquals("Completa correo y contrasena", setup.messenger.messages.first())
    }

    @Test
    fun registerWithExistingEmailShowsError() = runTest {
        val setup = Setup()

        setup.viewModel.register(NewUser("Otra Ana", "ana@test.com", "x", ""))

        assertEquals("Este correo ya existe", setup.messenger.messages.first())
        assertNull(setup.session.currentUserId.value)
    }

    @Test
    fun registerCreatesTheUserSignsInAndGoesHome() = runTest {
        val setup = Setup()

        setup.viewModel.register(NewUser("Luis", "luis@test.com", "clave", "Cocinero"))

        assertEquals(2, setup.session.currentUserId.value)
        assertEquals(AppDestination.Home, setup.navigator.state.value.destination)
        assertEquals("Luis", setup.users.getById(2)?.name)
    }

    @Test
    fun persistedSessionIsRestoredAfterBootstrap() = runTest {
        val setup = Setup(persistedUserId = 1)

        assertEquals(AppDestination.Home, setup.navigator.state.value.destination)
        assertEquals(1, setup.navigator.state.value.selectedUserId)
    }

    @Test
    fun persistedSessionOfAMissingUserIsCleared() = runTest {
        val setup = Setup(persistedUserId = 99)

        assertNull(setup.session.currentUserId.value)
        assertEquals(AppDestination.Welcome, setup.navigator.state.value.destination)
    }

    @Test
    fun bootstrapFailureIsReportedToTheUser() = runTest {
        val setup = Setup(persistedUserId = 1, bootstrapFailure = IllegalStateException("disco lleno"))

        assertEquals("Error inicializando datos: disco lleno", setup.messenger.messages.first())
        assertEquals(AppDestination.Welcome, setup.navigator.state.value.destination)
    }

    @Test
    fun recoverPasswordReportsAndReturnsToLogin() = runTest {
        val setup = Setup()

        setup.viewModel.recoverPassword("ana@test.com")

        assertEquals("Si el correo existe, te enviamos instrucciones", setup.messenger.messages.first())
        assertEquals(AppDestination.Login, setup.navigator.state.value.destination)
    }

    @Test
    fun logoutClearsTheSessionAndReturnsToWelcome() = runTest {
        val setup = Setup(persistedUserId = 1)

        setup.viewModel.logout()

        assertNull(setup.session.currentUserId.value)
        assertEquals(AppDestination.Welcome, setup.navigator.state.value.destination)
    }
}
