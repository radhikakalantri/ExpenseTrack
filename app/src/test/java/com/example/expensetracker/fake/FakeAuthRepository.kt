package com.example.expensetracker.fake

import com.example.expensetracker.domain.model.User
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.OtpRequestResult
import com.example.expensetracker.domain.repository.OtpVerifyResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * In-memory fake used by domain-layer tests. Deliberately does NOT depend
 * on Android, Room, or the real (demo) OTP generation code — it's driven
 * entirely by the test so behavior is fully predictable.
 */
class FakeAuthRepository : AuthRepository {

    var otpToReturn: String = "123456"
    var shouldFailSend: Boolean = false
    var userIdCounter: Long = 1

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser

    private val _isSessionResolved = MutableStateFlow(true)
    override val isSessionResolved: StateFlow<Boolean> = _isSessionResolved

    private val pendingCodes = mutableMapOf<String, String>()
    private val registeredUsers = mutableMapOf<String, User>()

    override suspend fun sendOtp(phoneNumber: String, activityProvider: () -> Any?): OtpRequestResult {
        if (shouldFailSend) return OtpRequestResult.Error("Simulated send failure")
        pendingCodes[phoneNumber] = otpToReturn
        return OtpRequestResult.DemoCodeSent(demoOtpCode = otpToReturn, expiresInSeconds = 300)
    }

    override suspend fun verifyOtp(phoneNumber: String, code: String): OtpVerifyResult {
        val expected = pendingCodes[phoneNumber] ?: return OtpVerifyResult.Error("Request a new code first")
        if (expected != code) return OtpVerifyResult.Error("Incorrect code")

        pendingCodes.remove(phoneNumber)
        val user = registeredUsers.getOrPut(phoneNumber) {
            User(id = userIdCounter++, phoneNumber = phoneNumber, displayName = phoneNumber)
        }
        _currentUser.value = user
        return OtpVerifyResult.Success(user)
    }

    override suspend fun logout() {
        _currentUser.value = null
    }

    override suspend fun updateDisplayName(userId: Long, displayName: String): User {
        val updated = (_currentUser.value ?: registeredUsers.values.firstOrNull { it.id == userId })
            ?.copy(displayName = displayName)
            ?: User(id = userId, phoneNumber = "", displayName = displayName)
        registeredUsers[updated.phoneNumber] = updated
        _currentUser.value = updated
        return updated
    }
}
