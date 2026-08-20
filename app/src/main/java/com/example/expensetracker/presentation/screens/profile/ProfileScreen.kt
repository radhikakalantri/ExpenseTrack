package com.example.expensetracker.presentation.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expensetracker.presentation.components.AppTextField
import com.example.expensetracker.presentation.theme.AccentPurpleEnd
import com.example.expensetracker.presentation.theme.AccentPurpleStart
import com.example.expensetracker.presentation.theme.AccentTealEnd
import com.example.expensetracker.presentation.theme.AccentTealStart
import com.example.expensetracker.presentation.theme.GreenPrimary
import com.example.expensetracker.presentation.theme.GreenPrimaryDark
import com.example.expensetracker.presentation.util.formatAmount
import java.time.format.DateTimeFormatter
import java.util.Locale

private val heroGradient = Brush.linearGradient(listOf(GreenPrimary, GreenPrimaryDark))
private val avatarGradient = Brush.linearGradient(listOf(AccentPurpleStart, AccentPurpleEnd))
private val incomeCardGradient = Brush.linearGradient(listOf(AccentTealStart, AccentTealEnd))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var isEditingName by remember { mutableStateOf(false) }
    var nameInput by remember(state.user?.displayName) { mutableStateOf(state.user?.displayName.orEmpty()) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(state.nameEdit.justSaved) {
        if (state.nameEdit.justSaved) {
            isEditingName = false
            viewModel.clearNameEditFeedback()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            ProfileHeader(
                displayName = state.user?.displayName.orEmpty(),
                phoneNumber = state.user?.phoneNumber.orEmpty(),
                isEditingName = isEditingName,
                nameInput = nameInput,
                onNameInputChange = { nameInput = it },
                isSaving = state.nameEdit.isSaving,
                nameError = state.nameEdit.error,
                onStartEdit = {
                    nameInput = state.user?.displayName.orEmpty()
                    isEditingName = true
                },
                onConfirmEdit = { viewModel.updateDisplayName(nameInput) },
                onCancelEdit = { isEditingName = false }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Transactions",
                    value = state.transactionCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Total Spent",
                    value = state.totalSpent.formatAmount(state.preferences.currencySymbol),
                    modifier = Modifier.weight(1f),
                    gradient = null
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(incomeCardGradient, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Total Income Tracked", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                        Text(
                            state.totalIncome.formatAmount(state.preferences.currencySymbol),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            state.user?.let { user ->
                Text(
                    "Member since ${user.memberSince.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            TextButton(
                onClick = { showLogoutConfirm = true },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(Icons.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log out", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Log out?") },
            text = { Text("You'll need to verify your phone number again to sign back in.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    viewModel.logout(onLoggedOut)
                }) { Text("Log out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileHeader(
    displayName: String,
    phoneNumber: String,
    isEditingName: Boolean,
    nameInput: String,
    onNameInputChange: (String) -> Unit,
    isSaving: Boolean,
    nameError: String?,
    onStartEdit: () -> Unit,
    onConfirmEdit: () -> Unit,
    onCancelEdit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(heroGradient, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .padding(vertical = 24.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(avatarGradient, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = (displayName.firstOrNull()?.uppercaseChar() ?: '?').toString(),
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isEditingName) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppTextField(
                    value = nameInput,
                    onValueChange = onNameInputChange,
                    label = "Display name",
                    isError = nameError != null,
                    supportingText = nameError,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    TextButton(onClick = onCancelEdit, enabled = !isSaving) {
                        Text("Cancel", color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = onConfirmEdit, enabled = !isSaving) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save", color = Color.White)
                        }
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    displayName.ifBlank { "Your name" },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(onClick = onStartEdit, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit name", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Phone, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(phoneNumber, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    gradient: Brush? = null
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (gradient == null) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.then(
            if (gradient != null) Modifier.background(gradient, RoundedCornerShape(16.dp)) else Modifier
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (gradient == null) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (gradient == null) MaterialTheme.colorScheme.onSurface else Color.White
            )
        }
    }
}
