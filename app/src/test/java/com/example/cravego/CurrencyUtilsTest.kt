package com.example.cravego

import com.example.cravego.util.CurrencyUtils
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyUtilsTest {

    @Test
    fun testFormatRupiah() {
        val amount = 28000.0
        val formatted = CurrencyUtils.formatRupiah(amount)

        assertTrue("Formatted currency should contain '28'", formatted.contains("28"))
        assertTrue("Formatted currency should contain 'Rp'", formatted.contains("Rp"))
    }

    @Test
    fun testFormatRupiahZeroAndLargeValues() {
        val zeroFormatted = CurrencyUtils.formatRupiah(0.0)
        assertTrue("Zero amount should contain '0'", zeroFormatted.contains("0"))

        val largeFormatted = CurrencyUtils.formatRupiah(1500000.0)
        assertTrue("Large amount should contain '1.500.000' or '1,500,000'", largeFormatted.contains("1.500.000") || largeFormatted.contains("1,500,000"))
    }
}
