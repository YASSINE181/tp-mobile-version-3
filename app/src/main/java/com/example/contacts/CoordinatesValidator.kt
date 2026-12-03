package com.example.contacts

enum class CoordinateError {
    INVALID_NUMBER,
    INCOMPLETE,
    LATITUDE_RANGE,
    LONGITUDE_RANGE
}

data class ParsedCoordinates(
    val latitude: Double?,
    val longitude: Double?,
    val error: CoordinateError?
)

object CoordinatesValidator {
    fun parse(latitudeText: String, longitudeText: String): ParsedCoordinates {
        val latitudeInput = latitudeText.trim().replace(',', '.')
        val longitudeInput = longitudeText.trim().replace(',', '.')

        if (latitudeInput.isEmpty() && longitudeInput.isEmpty()) {
            return ParsedCoordinates(null, null, null)
        }
        if (latitudeInput.isEmpty() || longitudeInput.isEmpty()) {
            return ParsedCoordinates(null, null, CoordinateError.INCOMPLETE)
        }

        val latitude = latitudeInput.toDoubleOrNull()
            ?: return ParsedCoordinates(null, null, CoordinateError.INVALID_NUMBER)
        val longitude = longitudeInput.toDoubleOrNull()
            ?: return ParsedCoordinates(null, null, CoordinateError.INVALID_NUMBER)

        if (latitude !in -90.0..90.0) {
            return ParsedCoordinates(null, null, CoordinateError.LATITUDE_RANGE)
        }
        if (longitude !in -180.0..180.0) {
            return ParsedCoordinates(null, null, CoordinateError.LONGITUDE_RANGE)
        }

        return ParsedCoordinates(latitude, longitude, null)
    }
}
