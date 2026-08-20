package com.example.expensetracker.data.auth

import com.example.expensetracker.data.local.dao.UserDao
import com.example.expensetracker.data.local.entity.UserEntity
import com.example.expensetracker.domain.model.User
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.OtpRequestResult
import com.example.expensetracker.domain.repository.OtpVerifyResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) : AuthRepository {

    private data class PendingOtp(val code: String, val expiresAtMillis: Long)

    companion object {
        private const val OTP_VALID_SECONDS = 300 // 5 minutes
        private const val OTP_LENGTH = 6
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pendingOtps = ConcurrentHashMap<String, PendingOtp>()
    private val secureRandom = SecureRandom()

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isSessionResolved = MutableStateFlow(false)
    override val isSessionResolved: StateFlow<Boolean> = _isSessionResolved.asStateFlow()

    init {
        // Restore session on process start if a user was previously logged in.
        scope.launch {
            try {
                sessionManager.currentUserId.value?.let { userId ->
                    userDao.findById(userId)?.let { entity ->
                        _currentUser.value = entity.toDomain()
                    }
                }
            } catch (e: Exception) {
                // Silently fail session restoration; user will land on login screen.
            } finally {
                _isSessionResolved.value = true
            }
        }
    }

    override suspend fun sendOtp(phoneNumber: String, activityProvider: () -> Any?): OtpRequestResult {
        val code = (1..OTP_LENGTH).joinToString("") { secureRandom.nextInt(10).toString() }
        pendingOtps[phoneNumber] = PendingOtp(
            code = code,
            expiresAtMillis = System.currentTimeMillis() + OTP_VALID_SECONDS * 1000L
        )
        // In this demo implementation, we return the code directly to the UI
        // because there is no real SMS gateway configured.
        return OtpRequestResult.DemoCodeSent(demoOtpCode = code, expiresInSeconds = OTP_VALID_SECONDS)
    }

    override suspend fun verifyOtp(phoneNumber: String, code: String): OtpVerifyResult = withContext(Dispatchers.IO) {
        val pending = pendingOtps[phoneNumber]
            ?: return@withContext OtpVerifyResult.Error("Request a new code first")

        if (System.currentTimeMillis() > pending.expiresAtMillis) {
            pendingOtps.remove(phoneNumber)
            return@withContext OtpVerifyResult.Error("Code expired \u2014 request a new one")
        }
        if (pending.code != code) {
            return@withContext OtpVerifyResult.Error("Incorrect code")
        }

        pendingOtps.remove(phoneNumber)

        try {
            val existing = userDao.findByPhoneNumber(phoneNumber)
            val user = if (existing != null) {
                existing
            } else {
                val newUser = UserEntity(phoneNumber = phoneNumber, displayName = phoneNumber)
                val newId = userDao.insert(newUser)
                newUser.copy(id = newId)
            }

            sessionManager.setCurrentUser(user.id)
            _currentUser.value = user.toDomain()
            OtpVerifyResult.Success(user.toDomain())
        } catch (e: Exception) {
            OtpVerifyResult.Error("Database error: ${e.message}")
        }
    }

    override suspend fun logout() {
        sessionManager.clearSession()
        _currentUser.value = null
    }

    override suspend fun updateDisplayName(userId: Long, displayName: String): User = withContext(Dispatchers.IO) {
        userDao.updateDisplayName(userId, displayName)
        val updated = userDao.findById(userId)?.toDomain()
            ?: User(id = userId, phoneNumber = "", displayName = displayName)
        _currentUser.value = updated
        updated
    }

    private fun UserEntity.toDomain() = User(
        id = id,
        phoneNumber = phoneNumber,
        displayName = displayName,
        memberSince = LocalDate.ofEpochDay(joinedEpochDay)
    )
}
