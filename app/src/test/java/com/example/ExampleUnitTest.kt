package com.example

import com.example.model.MOVIE_PRICE_UGX
import com.example.model.MovieCatalog
import com.example.model.PaymentProvider
import com.example.model.PhoneValidationResult
import com.example.model.maskPhoneNumber
import com.example.model.validateUgandanPhone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allCatalogMoviesCost2000Ugx() {
        assertTrue(MovieCatalog.movies.isNotEmpty())
        assertTrue(MovieCatalog.movies.all { it.priceUgx == MOVIE_PRICE_UGX && it.priceUgx == 2000L })
    }

    @Test
    fun mtnPhoneValidationAcceptsLocalAnd256Formats() {
        val local = validateUgandanPhone("0772123456", PaymentProvider.MTN_MOMO)
        assertTrue(local is PhoneValidationResult.Valid)
        assertEquals("0772123456", (local as PhoneValidationResult.Valid).normalizedNumber)

        val intl = validateUgandanPhone("+256782123456", PaymentProvider.MTN_MOMO)
        assertTrue(intl is PhoneValidationResult.Valid)
        assertEquals("0782123456", (intl as PhoneValidationResult.Valid).normalizedNumber)
    }

    @Test
    fun airtelPhoneValidationAcceptsAirtelAndRejectsMtnPrefix() {
        val validAirtel = validateUgandanPhone("0752987654", PaymentProvider.AIRTEL_MONEY)
        assertTrue(validAirtel is PhoneValidationResult.Valid)

        val mtnOnAirtel = validateUgandanPhone("0772123456", PaymentProvider.AIRTEL_MONEY)
        assertTrue(mtnOnAirtel is PhoneValidationResult.Invalid)
    }

    @Test
    fun phoneMaskingHidesMiddleDigits() {
        assertEquals("077 ••• 456", maskPhoneNumber("0772123456"))
    }
}
