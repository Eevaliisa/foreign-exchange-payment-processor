package org.eeva.feppwebapp.exception

import java.time.OffsetDateTime

data class ErrorResponse(
    val timestamp: OffsetDateTime = OffsetDateTime.now(),
    val status: Int,
    val message: String,
    val errors: List<ValidationFieldError>? = null
)

data class ValidationFieldError(
    val field: String,
    val message: String
)
