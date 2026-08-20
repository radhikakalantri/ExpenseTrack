package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.repository.OtpRequestResult
import com.example.expensetracker.domain.repository.OtpVerifyResult
import com.example.expensetracker.fake.FakeAuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthUseCasesTest {

    private lateinit var repository: FakeAuthRepository
    private lateinit var sendOtp: SendOtpUseCase
    private lateinit var verifyOtp: VerifyOtpUseCase

    @Before
    fun setUp() {
        repository = FakeAuthRepository()
        sendOtp = SendOtpUseCase(repository)
        verifyOtp = VerifyOtpUseCase(repository)
    }

    @Test
    fun `sendOtp rejects an invalid phone number before touching the repository`() = runTest {
        val result = sendOtp("not-a-phone")
        assertTrue(result is OtpRequestResult.Error)
    }

    @Test
    fun `sendOtp accepts a valid phone number and returns a code`() = runTest {
        val result = sendOtp("+15551234567")
        assertTrue(result is OtpRequestResult.DemoCodeSent)
        assertEquals("123456", (result as OtpRequestResult.DemoCodeSent).demoOtpCode)
    }

    @Test
    fun `verifyOtp rejects a code that is not 6 digits`() = runTest {
        sendOtp("+15551234567")
        val result = verifyOtp("+15551234567", "123")
        assertTrue(result is OtpVerifyResult.Error)
    }

    @Test
    fun `verifyOtp rejects a code with non-digit characters`() = runTest {
        sendOtp("+15551234567")
        val result = verifyOtp("+15551234567", "12a456")
        assertTrue(result is OtpVerifyResult.Error)
    }

    @Test
    fun `verifyOtp succeeds with the correct code and returns a user`() = runTest {
        sendOtp("+15551234567")
        val result = verifyOtp("+15551234567", "123456")
        assertTrue(result is OtpVerifyResult.Success)
        assertEquals("+15551234567", (result as OtpVerifyResult.Success).user.phoneNumber)
    }

    @Test
    fun `verifyOtp fails with an incorrect code`() = runTest {
        sendOtp("+15551234567")
        val result = verifyOtp("+15551234567", "999999")
        assertTrue(result is OtpVerifyResult.Error)
    }

    @Test
    fun `two different phone numbers become two different users`() = runTest {
        sendOtp("+15551111111")
        val userA = (verifyOtp("+15551111111", "123456") as OtpVerifyResult.Success).user

        sendOtp("+15552222222")
        val userB = (verifyOtp("+15552222222", "123456") as OtpVerifyResult.Success).user

        assertTrue(userA.id != userB.id)
    }

    @Test
    fun `the same phone number logging in twice returns the same user id`() = runTest {
        sendOtp("+15551234567")
        val first = (verifyOtp("+15551234567", "123456") as OtpVerifyResult.Success).user

        repository.logout()

        sendOtp("+15551234567")
        val second = (verifyOtp("+15551234567", "123456") as OtpVerifyResult.Success).user

        assertEquals(first.id, second.id)
    }
}
