package com.example.weathercalendar

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class DateUtilsTest {

    @Test
    fun `today is not in the past`() {
        val today = LocalDate.now()
        assertFalse(today.isBefore(LocalDate.now()))
    }

    @Test
    fun `yesterday is in the past`() {
        val yesterday = LocalDate.now().minusDays(1)
        assertTrue(yesterday.isBefore(LocalDate.now()))
    }

    @Test
    fun `tomorrow is in the future`() {
        val tomorrow = LocalDate.now().plusDays(1)
        assertTrue(tomorrow.isAfter(LocalDate.now()))
    }

    @Test
    fun `today is not in the future`() {
        val today = LocalDate.now()
        assertFalse(today.isAfter(LocalDate.now()))
    }

    @Test
    fun `date parsing works correctly`() {
        val dateStr = "2024-01-15"
        val date = LocalDate.parse(dateStr)
        assertEquals(2024, date.year)
        assertEquals(1, date.monthValue)
        assertEquals(15, date.dayOfMonth)
    }

    @Test
    fun `date to string works correctly`() {
        val date = LocalDate.of(2024, 1, 15)
        assertEquals("2024-01-15", date.toString())
    }
}
