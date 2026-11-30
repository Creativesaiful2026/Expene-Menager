package com.example

import com.example.core.AppLanguage
import com.example.core.MoneyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatterTest {

    @Test
    fun parseBdtToMinor_exactIntegerPaisa() {
        assertEquals(12500L, MoneyFormatter.parseBdtToMinor("125"))
        assertEquals(12550L, MoneyFormatter.parseBdtToMinor("125.5"))
        assertEquals(12505L, MoneyFormatter.parseBdtToMinor("125.05"))
        assertEquals(150000L, MoneyFormatter.parseBdtToMinor("১,৫০০"))
        assertEquals(5025L, MoneyFormatter.parseBdtToMinor("৫০.২৫"))
        assertNull(MoneyFormatter.parseBdtToMinor(""))
        assertNull(MoneyFormatter.parseBdtToMinor("abc"))
    }

    @Test
    fun formatBdt_bengaliAndEnglish() {
        assertEquals("৳ ১,২৫,০০০", MoneyFormatter.formatBdt(12500000L, AppLanguage.BN))
        assertEquals("৳ 1,25,000.50", MoneyFormatter.formatBdt(12500050L, AppLanguage.EN))
        assertEquals("-৳ ৫০.২৫", MoneyFormatter.formatBdt(-5025L, AppLanguage.BN))
    }

    @Test
    fun previousMonthKey_handlesYearRollover() {
        assertEquals("2025-12", MoneyFormatter.previousMonthKey("2026-01"))
        assertEquals("2026-10", MoneyFormatter.previousMonthKey("2026-11"))
    }
}
