package com.example.expensetracker.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import com.example.expensetracker.presentation.components.CategoryPieChart
import com.example.expensetracker.presentation.components.ExpenseListItem
import com.example.expensetracker.presentation.components.FilterSortBottomSheet
import com.example.expensetracker.presentation.theme.GreenPrimary
import com.example.expensetracker.presentation.theme.GreenPrimaryDark
import com.example.expensetracker.presentation.theme.ExpenseRed
import com.example.expensetracker.presentation.theme.IncomeGreen
import com.example.expensetracker.presentation.util.displayLabel
import com.example.expensetracker.presentation.util.formatAmount
import com.example.expensetracker.presentation.util.formatDayHeader
import kotlinx.coroutines.launch

private val heroGradient = Brush.linearGradient(listOf(GreenPrimary, GreenPrimaryDark))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddExpense: () -> Unit,
    onEditExpense: (Long) -> Unit,
    onNavigateStats: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateProfile: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddExpense, containerColor = GreenPrimary) {
                Icon(Icons.Filled.Add, contentDescription = "Add expense", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            item {
                DashboardHero(
                    userDisplayName = state.userDisplayName,
                    monthLabel = state.selectedMonth.displayLabel(),
                    balance = state.summary.balance,
                    income = state.summary.totalIncome,
                    expense = state.summary.totalExpense,
                    currencySymbol = state.preferences.currencySymbol,
                    hasFilterActive = state.filter.isActive,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onFilterClick = { showFilterSheet = true },
                    onStatsClick = onNavigateStats,
                    onSettingsClick = onNavigateSettings,
                    onProfileClick = onNavigateProfile,
                    onLogoutClick = { showLogoutConfirm = true }
                )
            }

            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CategoryPieChart(
                        data = state.summary.byCategory,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                }
            }

            item {
                Text(
                    "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (state.expenses.isEmpty() && !state.isLoading) {
                item {
                    EmptyState(modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp))
                }
            } else {
                val grouped = state.expenses.groupBy { it.date }.toSortedMap(compareByDescending { it })
                grouped.forEach { (date, expensesForDate) ->
                    item(key = "header_$date") {
                        Text(
                            text = date.formatDayHeader(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    items(expensesForDate, key = { it.id }) { expense ->
                        ExpenseListItem(
                            expense = expense,
                            currencySymbol = state.preferences.currencySymbol,
                            onClick = { onEditExpense(expense.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showFilterSheet) {
        FilterSortBottomSheet(
            currentFilter = state.filter,
            allCategories = state.allCategories,
            sheetState = sheetState,
            onApply = { newFilter ->
                viewModel.applyFilter(newFilter)
                scope.launch {
                    sheetState.hide()
                    showFilterSheet = false
                }
            },
            onDismiss = {
                scope.launch {
                    sheetState.hide()
                    showFilterSheet = false
                }
            }
        )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardHero(
    userDisplayName: String,
    monthLabel: String,
    balance: Double,
    income: Double,
    expense: Double,
    currencySymbol: String,
    hasFilterActive: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onFilterClick: () -> Unit,
    onStatsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(heroGradient, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onProfileClick)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        (userDisplayName.firstOrNull()?.uppercaseChar() ?: '?').toString(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        if (userDisplayName.isNotBlank()) "Hi, $userDisplayName" else "Hi there",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text("Here's your spending overview", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
            }
            Row {
                IconButton(onClick = onFilterClick) {
                    BadgedBox(badge = { if (hasFilterActive) Badge() }) {
                        Icon(Icons.Filled.FilterList, contentDescription = "Filter & Sort", tint = Color.White)
                    }
                }
                IconButton(onClick = onStatsClick) {
                    Icon(Icons.Filled.BarChart, contentDescription = "Statistics", tint = Color.White)
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White)
                }
                IconButton(onClick = onLogoutClick) {
                    Icon(Icons.Filled.Logout, contentDescription = "Log out", tint = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPreviousMonth) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month", tint = Color.White)
            }
            Text(monthLabel, color = Color.White, style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onNextMonth) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Next month", tint = Color.White)
            }
        }

        Text(
            "Total Balance",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 13.sp
        )
        Text(
            balance.formatAmount(currencySymbol),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                .padding(vertical = 14.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PillStat(label = "Income", amount = income, color = IncomeGreen, currencySymbol = currencySymbol)
            Box(
                modifier = Modifier
                    .size(1.dp, 32.dp)
                    .background(Color.White.copy(alpha = 0.3f))
            )
            PillStat(label = "Expenses", amount = expense, color = ExpenseRed, currencySymbol = currencySymbol)
        }
    }
}

@Composable
private fun PillStat(label: String, amount: Double, color: Color, currencySymbol: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
        Text(
            amount.formatAmount(currencySymbol),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No transactions this month",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Tap + to add your first expense or income",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
