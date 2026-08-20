package com.example.expensetracker.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.domain.model.SortOption
import com.example.expensetracker.domain.model.TransactionType

/**
 * Bottom sheet that lets the user filter the transaction list by type
 * (expense / income) and category, and choose a sort order. Changes are
 * staged locally and only applied when "Apply" is tapped, so backing out
 * (or dismissing the sheet) doesn't mutate the list mid-edit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSortBottomSheet(
    currentFilter: ExpenseFilter,
    allCategories: List<Category>,
    sheetState: SheetState,
    onApply: (ExpenseFilter) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTypes by remember { mutableStateOf(currentFilter.types) }
    var selectedCategoryIds by remember { mutableStateOf(currentFilter.categoryIds) }
    var selectedSort by remember { mutableStateOf(currentFilter.sortOption) }

    val visibleCategories = if (selectedTypes.isEmpty()) {
        allCategories
    } else {
        allCategories.filter { it.type in selectedTypes }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Text("Filter & Sort", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            Text("Type", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = TransactionType.EXPENSE in selectedTypes,
                    onClick = {
                        selectedTypes = toggle(selectedTypes, TransactionType.EXPENSE)
                        selectedCategoryIds = emptySet()
                    },
                    label = { Text("Expense") }
                )
                FilterChip(
                    selected = TransactionType.INCOME in selectedTypes,
                    onClick = {
                        selectedTypes = toggle(selectedTypes, TransactionType.INCOME)
                        selectedCategoryIds = emptySet()
                    },
                    label = { Text("Income") }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("Category", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            if (visibleCategories.isEmpty()) {
                Text(
                    "No categories to filter by",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visibleCategories, key = { it.id }) { category ->
                        FilterChip(
                            selected = category.id in selectedCategoryIds,
                            onClick = { selectedCategoryIds = toggle(selectedCategoryIds, category.id) },
                            label = { Text(category.name) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))

            Text("Sort by", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            SortOption.entries.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedSort == option,
                        onClick = { selectedSort = option }
                    )
                    Text(option.label, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        selectedTypes = emptySet()
                        selectedCategoryIds = emptySet()
                        selectedSort = SortOption.DATE_DESC
                        onApply(ExpenseFilter())
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset")
                }
                TextButton(
                    onClick = {
                        onApply(
                            ExpenseFilter(
                                types = selectedTypes,
                                categoryIds = selectedCategoryIds,
                                sortOption = selectedSort
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Apply")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun <T> toggle(set: Set<T>, value: T): Set<T> =
    if (value in set) set - value else set + value
