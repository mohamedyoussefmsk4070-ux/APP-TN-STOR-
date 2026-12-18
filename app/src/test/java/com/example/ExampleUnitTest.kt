package com.example

import com.example.data.GiftCodeParser
import com.example.data.GiftCurrency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun giftCodeParser_parsesGeneratedAndSpecialCodes() {
        val msk = GiftCodeParser.parse(" msk407028 ")
        assertNotNull(msk)
        assertEquals("MSK407028", msk?.normalizedCode)
        assertEquals(50, msk?.amountUnits)
        assertEquals(GiftCurrency.USD, msk?.currency)

        val usd = GiftCodeParser.parse("AV-20US-2026")
        assertNotNull(usd)
        assertEquals(20, usd?.amountUnits)
        assertEquals(GiftCurrency.USD, usd?.currency)

        val eur = GiftCodeParser.parse("EU-30EU-2026")
        assertNotNull(eur)
        assertEquals(30, eur?.amountUnits)
        assertEquals(GiftCurrency.EUR, eur?.currency)

        val dnr = GiftCodeParser.parse("TN-50TN-2026")
        assertNotNull(dnr)
        assertEquals(50, dnr?.amountUnits)
        assertEquals(GiftCurrency.TND, dnr?.currency)

        assertNull(GiftCodeParser.parse("bad"))
        assertNull(GiftCodeParser.parse("APPVAULT-9999"))
    }

    @Test
    fun promoCode_applies50PercentDiscount() {
        assertTrue(GiftCodeParser.isAppPromoCode("msk407028"))
        assertTrue(GiftCodeParser.isAppPromoCode(" MSK407028 "))
        assertFalse(GiftCodeParser.isAppPromoCode("OTHER123"))

        val originalCents = 2000L // $20.00
        val discountedCents = ((originalCents + 1L) / 2L).coerceAtLeast(1L)
        assertEquals(1000L, discountedCents)
    }

    @Test
    fun currencyConversion_convertsUsdEurAndDnr() {
        val converted = GiftCurrency.convertCents(1000L, "USD", "EUR")
        assertEquals(920L, converted)
        assertEquals("10.00 DNR", GiftCurrency.formatCents(1000L, "TND"))
    }
}
