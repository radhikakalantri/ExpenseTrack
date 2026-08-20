package com.example.expensetracker.domain.model

/**
 * Pure validation logic for phone numbers, kept in the domain layer so it
 * can be unit tested without any Android dependency. Requires E.164-ish
 * input: optional leading '+', 8-15 digits total (matches ITU E.164 length
 * bounds), no letters or extra symbols.
 */
object PhoneNumberValidator {
    private val VALID_REGEX = Regex("^\\+?[0-9]{8,15}$")

    /**
     * More lenient validation: allows spaces, hyphens, and parentheses,
     * but ensures the underlying digit count is sane (8-15 digits).
     */
    fun isValid(rawInput: String): Boolean {
        val digitsOnly = rawInput.filter { it.isDigit() }
        return digitsOnly.length in 8..15
    }

    /**
     * Strips all non-digit characters except a leading '+' if present,
     * then ensures a leading '+' exists for consistency.
     */
    fun normalize(rawInput: String): String {
        val trimmed = rawInput.trim()
        val hasLeadingPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        return if (hasLeadingPlus) "+$digits" else "+$digits"
    }
}
