package com.caretrack.app.core.common

/**
 * Represents a domain validation outcome.
 */
sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String) : ValidationResult
}
