package com.habiba.salonos.shared.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class UserFacingErrorsTest {
    @Test
    fun `sync payload details are not shown to users`() {
        val message = UserFacingErrors.saveFailure(IllegalArgumentException("Sync payload missing entityId"))

        assertEquals("Could not save the record. Please try again.", message)
        assertFalse(message.contains("entityId"))
    }
}
