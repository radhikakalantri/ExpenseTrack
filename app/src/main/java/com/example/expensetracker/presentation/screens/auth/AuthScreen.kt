package com.example.expensetracker.presentation.screens.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expensetracker.presentation.theme.GreenPrimary
import com.example.expensetracker.presentation.theme.GreenPrimaryDark

private val heroGradient = Brush.verticalGradient(listOf(GreenPrimary, GreenPrimaryDark))

@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activityProvider: () -> Any? = { context as? Activity }
    val scrollState = rememberScrollState()

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess) onLoginSuccess()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(heroGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Expense Tracker",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Form Section
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    )
                    .padding(24.dp)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(scrollState)
                ) {
                    when (state.step) {
                        AuthStep.ENTER_PHONE -> PhoneEntryTopContent(state, viewModel)
                        AuthStep.ENTER_OTP -> OtpEntryTopContent(state, viewModel)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (state.step) {
                    AuthStep.ENTER_PHONE -> PhoneEntryBottomContent(state, viewModel, activityProvider)
                    AuthStep.ENTER_OTP -> OtpEntryBottomContent(state, viewModel, activityProvider)
                }
            }
        }
    }
}

@Composable
private fun PhoneEntryTopContent(state: AuthUiState, viewModel: AuthViewModel) {
    Text("Welcome", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Text(
        "Enter your phone number to sign in",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(24.dp))

    com.example.expensetracker.presentation.components.AppTextField(
        value = state.phoneNumber,
        onValueChange = viewModel::onPhoneNumberChange,
        label = "Phone number",
        placeholder = "+1 555 000 0000",
        leadingIcon = Icons.Filled.Phone,
        keyboardType = KeyboardType.Phone,
        isError = state.errorMessage != null,
        supportingText = state.errorMessage
    )
}

@Composable
private fun PhoneEntryBottomContent(state: AuthUiState, viewModel: AuthViewModel, activityProvider: () -> Any?) {
    com.example.expensetracker.presentation.components.GradientButton(
        text = "Send OTP",
        onClick = { viewModel.requestOtp(activityProvider) },
        enabled = state.phoneNumber.length >= 8,
        loading = state.isLoading
    )
}

@Composable
private fun OtpEntryTopContent(state: AuthUiState, viewModel: AuthViewModel) {
    Text("Verify number", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Text(
        "Code sent to ${state.phoneNumber}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    state.demoOtpHint?.let { code ->
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text(
                "Demo Code: $code",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }

    state.infoMessage?.let { info ->
        Spacer(modifier = Modifier.height(12.dp))
        Text(info, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }

    Spacer(modifier = Modifier.height(24.dp))

    com.example.expensetracker.presentation.components.AppTextField(
        value = state.otpCode,
        onValueChange = viewModel::onOtpChange,
        label = "6-digit code",
        placeholder = "000000",
        keyboardType = KeyboardType.NumberPassword,
        isError = state.errorMessage != null,
        supportingText = state.errorMessage
    )
}

@Composable
private fun OtpEntryBottomContent(state: AuthUiState, viewModel: AuthViewModel, activityProvider: () -> Any?) {
    Column {
        com.example.expensetracker.presentation.components.GradientButton(
            text = "Verify & Continue",
            onClick = viewModel::verifyOtp,
            enabled = state.otpCode.length == 6,
            loading = state.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = viewModel::changePhoneNumber) {
                Text("Change number")
            }
            TextButton(onClick = { viewModel.resendOtp(activityProvider) }) {
                Text("Resend code")
            }
        }
    }
}
