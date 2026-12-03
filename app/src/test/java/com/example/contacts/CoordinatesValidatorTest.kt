package com.example.contacts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoordinatesValidatorTest {
    @Test
    fun validCoordinatesAreParsed() {
        val result = CoordinatesValidator.parse("36,8065", "10.1815")
        assertNull(result.error)
        assertEquals(36.8065, result.latitude!!, 0.00001)
        assertEquals(10.1815, result.longitude!!, 0.00001)
    }

    @Test
    fun emptyCoordinatesAreAllowed() {
        val result = CoordinatesValidator.parse("", "")
        assertNull(result.error)
        assertNull(result.latitude)
        assertNull(result.longitude)
    }

    @Test
    fun incompleteCoordinatesAreRejected() {
        val result = CoordinatesValidator.parse("36.8", "")
        assertEquals(CoordinateError.INCOMPLETE, result.error)
    }

    @Test
    fun nonNumericCoordinatesAreRejected() {
        val result = CoordinatesValidator.parse("nord", "10")
        assertEquals(CoordinateError.INVALID_NUMBER, result.error)
    }

    @Test
    fun outOfRangeCoordinatesAreRejected() {
        assertEquals(
            CoordinateError.LATITUDE_RANGE,
            CoordinatesValidator.parse("91", "10").error
        )
        assertEquals(
            CoordinateError.LONGITUDE_RANGE,
            CoordinatesValidator.parse("36", "-181").error
        )
        assertTrue(CoordinatesValidator.parse("NaN", "10").error != null)
    }
}
