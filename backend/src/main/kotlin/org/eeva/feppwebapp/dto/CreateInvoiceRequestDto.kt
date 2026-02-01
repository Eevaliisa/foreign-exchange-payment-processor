package org.eeva.feppwebapp.dto

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import org.eeva.feppwebapp.entity.Currency

data class CreateInvoiceRequestDto(
    @field:NotBlank(message = "Recipient is required")
    @field:Size(min = 2, max = 255, message = "Recipient must be between 2 and 255 characters")
    @field:Pattern(
        regexp = "^[a-zA-Z0-9\\s.,'&-]+$",
        message = "Recipient can only contain letters, numbers, spaces, and basic punctuation (.,'&-)"
    )
    val recipient: String,

    @field:NotNull(message = "Invoice sum is required")
    @field:Positive(message = "Invoice sum must be positive")
    @field:DecimalMin(value = "0.01", message = "Invoice sum must be at least 0.01")
    @field:DecimalMax(value = "999999999.99", message = "Invoice sum cannot exceed 999,999,999.99")
    val invoiceSum: BigDecimal,

    @field:NotNull(message = "Currency is required")
    var currency: Currency,

    @field:NotBlank(message = "IBAN is required")
    @field:Size(min = 15, max = 34, message = "IBAN must be between 15 and 34 characters")
    @field:Pattern(
        regexp = "^[A-Za-z]{2}[0-9]{2}[A-Za-z0-9]+$",
        message = "IBAN must start with 2 letters, followed by 2 digits, and then alphanumeric characters"
    )
    val iban: String
)
