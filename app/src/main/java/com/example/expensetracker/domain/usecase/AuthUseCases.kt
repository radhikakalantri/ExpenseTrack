package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.PhoneNumberValidator
import com.example.expensetracker.domain.model.User
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.OtpRequestResult
import com.example.expensetracker.domain.repository.OtpVerifyResult
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class SendOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(phoneNumber: String, activityProvider: () -> Any? = { null }): OtpRequestResult {
        if (!PhoneNumberValidator.isValid(phoneNumber)) {
            return OtpRequestResult.Error("Enter a valid phone number, e.g. +15551234567")
        }
        return repository.sendOtp(PhoneNumberValidator.normalize(phoneNumber), activityProvider)
    }
}

class VerifyOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(phoneNumber: String, code: String): OtpVerifyResult {
        if (code.length != 6 || code.any { !it.isDigit() }) {
            return OtpVerifyResult.Error("Enter the 6-digit code")
        }
        return repository.verifyOtp(PhoneNumberValidator.normalize(phoneNumber), code)
    }
}

class LogoutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke() = repository.logout()
}

class UpdateDisplayNameUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(userId: Long, displayName: String): Result<User> {
        val trimmed = displayName.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty"))
        }
        if (trimmed.length > 50) {
            return Result.failure(IllegalArgumentException("Name is too long"))
        }
        return Result.success(repository.updateDisplayName(userId, trimmed))
    }
}

class GetCurrentUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): StateFlow<User?> = repository.currentUser
}

class GetSessionResolvedUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): StateFlow<Boolean> = repository.isSessionResolved
}
