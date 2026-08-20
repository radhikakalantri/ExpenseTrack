package com.example.expensetracker.presentation.util

import android.content.Context
import android.content.Intent
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.TransactionType

/**
 * Shares a single expense/income entry — e.g. to split a bill with someone
 * nearby. This uses Android's standard [Intent.ACTION_SEND] share sheet
 * rather than raw Bluetooth sockets/GATT: the system's own Bluetooth share
 * handler (visible as "Bluetooth" in the chooser dialog, alongside
 * WhatsApp/Messages/etc.) picks it up from there. That's the same mechanism
 * every app uses to "send via Bluetooth" — Android does not expose a public
 * API to push a file over Bluetooth without going through this share flow
 * (or asking the user to pair/discover devices manually), so this is the
 * correct and reliable way to implement it rather than hand-rolling
 * BluetoothAdapter/BluetoothSocket code, which would need runtime
 * permissions, a device-discovery UI, and real hardware to ever test.
 */
fun shareExpense(context: Context, expense: Expense, currencySymbol: String) {
    val sign = if (expense.type == TransactionType.EXPENSE) "-" else "+"
    val text = buildString {
        appendLine("💰 Expense Tracker")
        appendLine("${expense.category.name}: $sign$currencySymbol${"%,.2f".format(expense.amount)}")
        appendLine("Date: ${expense.date.formatShort()}")
        if (expense.note.isNotBlank()) appendLine("Note: ${expense.note}")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        putExtra(Intent.EXTRA_SUBJECT, "Expense: ${expense.category.name}")
    }

    val chooser = Intent.createChooser(intent, "Share expense via")
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK.takeIf { context !is android.app.Activity } ?: 0)
    context.startActivity(chooser)
}
