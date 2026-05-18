package com.example.weathercalendar

import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarLogicTest {

    @Test
    fun `month with 31 days is correct`() {
        val yearMonth = YearMonth.of(2024, 1)
        assertEquals(31, yearMonth.lengthOfMonth())
    }

    @Test
    fun `february 2024 has 29 days (leap year)`() {
        val yearMonth = YearMonth.of(2024, 2)
        assertEquals(29, yearMonth.lengthOfMonth())
    }

    @Test
    fun `february 2023 has 28 days`() {
        val yearMonth = YearMonth.of(2023, 2)
        assertEquals(28, yearMonth.lengthOfMonth())
    }

    @Test
    fun `first day of month calculation with monday start`() {
        // 2024-01-01 is Monday
        val firstDay = YearMonth.of(2024, 1).atDay(1)
        val dayOfWeek = (firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
        assertEquals(0, dayOfWeek) // Monday = 0 offset
    }

    @Test
    fun `first day of 2024-02 is thursday`() {
        // 2024-02-01 is Thursday
        val firstDay = YearMonth.of(2024, 2).atDay(1)
        val dayOfWeek = (firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
        assertEquals(3, dayOfWeek) // Thursday = 3 offset from Monday
    }

    @Test
    fun `previous month calculation`() {
        val jan2024 = YearMonth.of(2024, 1)
        val dec2023 = jan2024.minusMonths(1)
        assertEquals(2023, dec2023.year)
        assertEquals(12, dec2023.monthValue)
    }

    @Test
    fun `next month calculation`() {
        val dec2023 = YearMonth.of(2023, 12)
        val jan2024 = dec2023.plusMonths(1)
        assertEquals(2024, jan2024.year)
        assertEquals(1, jan2024.monthValue)
    }

    @Test
    fun `days in month generation`() {
        val yearMonth = YearMonth.of(2024, 1)
        val daysInMonth = yearMonth.lengthOfMonth()
        val firstDay = yearMonth.atDay(1)
        val dayOfWeek = (firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7

        // Total cells = empty days + days in month
        val totalCells = dayOfWeek + daysInMonth
        // Should fit in grid (7 columns)
        assertTrue(totalCells <= 42) // Max 6 rows * 7 columns
    }
}
