package com.example.application.data.session

import android.content.Context
import com.example.application.domain.model.UserId
import com.example.application.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPreferencesSessionRepository(context: Context) : SessionRepository {

    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private val _currentUserId = MutableStateFlow(
        preferences.getInt(KEY_LOGGED_USER_ID, NO_USER).takeIf { it > 0 }
    )
    override val currentUserId: StateFlow<UserId?> = _currentUserId.asStateFlow()

    override fun signIn(userId: UserId) {
        preferences.edit().putInt(KEY_LOGGED_USER_ID, userId).apply()
        _currentUserId.value = userId
    }

    override fun signOut() {
        preferences.edit().remove(KEY_LOGGED_USER_ID).apply()
        _currentUserId.value = null
    }

    private companion object {
        const val PREFERENCES_NAME = "app_session"
        const val KEY_LOGGED_USER_ID = "logged_user_id"
        const val NO_USER = -1
    }
}
