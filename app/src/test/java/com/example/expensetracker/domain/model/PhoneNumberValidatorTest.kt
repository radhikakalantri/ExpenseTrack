package com.example.expensetracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumberValidatorTest {

    @Test
    fun `valid E164 number with plus sign passes`() {
        assertTrue(PhoneNumberValidator.isValid("+15551234567"))
    }

    @Test
    fun `valid number without plus sign passes`() {
        assertTrue(PhoneNumberValidator.isValid("15551234567"))
    }

    @Test
    fun `number with letters fails`() {
        assertFalse(PhoneNumberValidator.isValid("+1555CALLME"))
    }

    @Test
    fun `too short number fails`() {
        assertFalse(PhoneNumberValidator.isValid("+123"))
    }

    @Test
    fun `too long number fails`() {
        assertFalse(PhoneNumberValidator.isValid("+1234567890123456"))
    }

    @Test
    fun `empty string fails`() {
        assertFalse(PhoneNumberValidator.isValid(""))
    }

    @Test
    fun `number with spaces or dashes fails`() {
        assertFalse(PhoneNumberValidator.isValid("+1 555 123 4567"))
        assertFalse(PhoneNumberValidator.isValid("+1-555-123-4567"))
    }

    @Test
    fun `normalize adds a leading plus when missing`() {
        assertEquals("+15551234567", PhoneNumberValidator.normalize("15551234567"))
    }

    @Test
    fun `normalize leaves an existing leading plus untouched`() {
        assertEquals("+15551234567", PhoneNumberValidator.normalize("+15551234567"))
    }

    @Test
    fun `normalize trims surrounding whitespace`() {
        assertEquals("+15551234567", PhoneNumberValidator.normalize("  +15551234567  "))
    }
}
