package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.User
import kotlinx.coroutines.flow.StateFlow

sealed class OtpRequestResult {
    /** Emitted by demo/local implementations that have no real SMS gateway,
     * so the UI can display the code directly. A real backend
     * (Firebase Phone Auth, Twilio Verify, etc.) should never emit this --
     * it should send the code over SMS and return [Sent] instead. */
    data class DemoCodeSent(val demoOtpCode: String, val expiresInSeconds: Int) : OtpRequestResult()

    /** A real SMS was dispatched; no code is available to the client. */
    data object Sent : OtpRequestResult()

    /** Firebase auto-retrieved the SMS code itself (Android's SMS Retriever
     * API) and already completed sign-in -- no code entry needed at all. */
    data class AutoVerified(val user: User) : OtpRequestResult()

    data class Error(val message: String) : OtpRequestResult()
}

sealed class OtpVerifyResult {
    data class Success(val user: User) : OtpVerifyResult()
    data class Error(val message: String) : OtpVerifyResult()
}

/**
 * NOTE ON A DELIBERATE CLEAN-ARCHITECTURE COMPROMISE:
 *
 * [sendOtp] takes an [activityProvider] -- a lambda the data layer can call
 * to obtain the current Activity -- because Firebase's
 * `PhoneAuthProvider.verifyPhoneNumber(...)` *requires* a live Activity
 * reference to attach its invisible reCAPTCHA / Play Integrity check. That
 * is a hard constraint of Firebase's API, not a design choice made here.
 *
 * Using `() -> Any?` instead of importing `android.app.Activity` directly
 * keeps this domain-layer file free of an Android SDK import (so it still
 * compiles as plain Kotlin/JVM and stays testable without Robolectric).
 * The data-layer implementation casts the result back to `Activity`. If
 * you swap in a backend that doesn't need this (Twilio, a custom REST
 * API), you can safely ignore [activityProvider] and it'll never be called.
 */
interface AuthRepository {
    /** The currently signed-in user, or null if logged out. Drives navigation. */
    val currentUser: StateFlow<User?>

    /** True once the stored session has been checked on process start. Lets
     * the UI show a brief loading state instead of flashing the login
     * screen for an already-logged-in user. */
    val isSessionResolved: StateFlow<Boolean>

    suspend fun sendOtp(phoneNumber: String, activityProvider: () -> Any?): OtpRequestResult
    suspend fun verifyOtp(phoneNumber: String, code: String): OtpVerifyResult
    suspend fun updateDisplayName(userId: Long, displayName: String): User
    suspend fun logout()
}
