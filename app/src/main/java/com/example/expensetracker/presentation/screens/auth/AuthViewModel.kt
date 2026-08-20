package com.example.expensetracker.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.repository.OtpRequestResult
import com.example.expensetracker.domain.repository.OtpVerifyResult
import com.example.expensetracker.domain.usecase.SendOtpUseCase
import com.example.expensetracker.domain.usecase.VerifyOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AuthStep { ENTER_PHONE, ENTER_OTP }

data class AuthUiState(
    val step: AuthStep = AuthStep.ENTER_PHONE,
    val phoneNumber: String = "",
    val otpCode: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    /** Only populated by demo/local auth implementations that have no real
     * SMS gateway; null when using a real backend like Firebase. */
    val demoOtpHint: String? = null,
    val infoMessage: String? = null,
    val loginSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val sendOtpUseCase: SendOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onPhoneNumberChange(value: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = value, errorMessage = null)
    }

    fun onOtpChange(value: String) {
        // Sanitize input: only digits, max 6 characters.
        val digits = value.filter { it.isDigit() }.take(6)
        _uiState.value = _uiState.value.copy(otpCode = digits, errorMessage = null)
    }

    /** [activityProvider] is required by real phone-auth backends (Firebase)
     * to attach their verification UI; demo/local backends ignore it. */
    fun requestOtp(activityProvider: () -> Any?) {
        val phone = _uiState.value.phoneNumber
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            try {
                when (val result = sendOtpUseCase(phone, activityProvider)) {
                    is OtpRequestResult.DemoCodeSent -> {
                        _uiState.value = _uiState.value.copy(
                            step = AuthStep.ENTER_OTP,
                            isLoading = false,
                            demoOtpHint = result.demoOtpCode,
                            infoMessage = null,
                            otpCode = ""
                        )
                    }
                    is OtpRequestResult.Sent -> {
                        _uiState.value = _uiState.value.copy(
                            step = AuthStep.ENTER_OTP,
                            isLoading = false,
                            demoOtpHint = null,
                            infoMessage = "We sent a code to ${_uiState.value.phoneNumber}",
                            otpCode = ""
                        )
                    }
                    is OtpRequestResult.AutoVerified -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, loginSuccess = true)
                    }
                    is OtpRequestResult.Error -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Connection error: ${e.message}")
            }
        }
    }

    fun resendOtp(activityProvider: () -> Any?) = requestOtp(activityProvider)

    fun changePhoneNumber() {
        _uiState.value = AuthUiState(phoneNumber = _uiState.value.phoneNumber)
    }

    fun verifyOtp() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            try {
                when (val result = verifyOtpUseCase(state.phoneNumber, state.otpCode)) {
                    is OtpVerifyResult.Success -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, loginSuccess = true)
                    }
                    is OtpVerifyResult.Error -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Error: ${e.message}")
            }
        }
    }
}
