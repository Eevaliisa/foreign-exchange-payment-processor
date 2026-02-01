package org.eeva.feppwebapp.exception

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.slf4j.LoggerFactory

@ControllerAdvice
class GlobalExceptionHandler {
    companion object {
        private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationErrors(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val validationFieldErrors = ex.bindingResult.fieldErrors.map { fieldError ->
            ValidationFieldError(
                field = fieldError.field,
                message = fieldError.defaultMessage ?: "Validation error"
            )
        }

        val errorResponse = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            message = "Validation failed",
            errors = validationFieldErrors
        )

        logger.warn("Validation error: {}", validationFieldErrors)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse)
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDatabaseConstraintViolations(ex: DataIntegrityViolationException): ResponseEntity<ErrorResponse> {
        logger.error("Database constraint violation", ex)

        val message = when {
            ex.message?.contains("invoice_sum") == true -> "Invoice sum must be greater than zero"
            ex.message?.contains("currency") == true -> "Invalid currency value. Must be EUR, USD, or GBP"
            else -> "Database constraint violation occurred"
        }

        val errorResponse = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            message = message
        )

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse)
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpectedExceptions(ex: Exception): ResponseEntity<ErrorResponse> {
        logger.error("Unexpected error occurred", ex)

        val errorResponse = ErrorResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            message = "An unexpected error occurred. Please try again later."
        )

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse)
    }
}