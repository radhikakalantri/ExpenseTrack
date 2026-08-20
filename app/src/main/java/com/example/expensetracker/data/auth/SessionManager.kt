package com.example.expensetracker.data.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists which user is currently logged in (their DB row id) using
 * SharedPreferences, so the session survives process death/app restart.
 */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currentUserId = MutableStateFlow(readUserId())
    val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    private fun readUserId(): Long? {
        val id = prefs.getLong(KEY_USER_ID, -1L)
        return if (id == -1L) null else id
    }

    fun setCurrentUser(userId: Long) {
        prefs.edit { putLong(KEY_USER_ID, userId) }
        _currentUserId.value = userId
    }

    fun clearSession() {
        prefs.edit { remove(KEY_USER_ID) }
        _currentUserId.value = null
    }

    companion object {
        private const val PREFS_NAME = "expense_tracker_session"
        private const val KEY_USER_ID = "key_current_user_id"
    }
}
