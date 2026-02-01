package org.eeva.feppwebapp.dto

import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID
import org.eeva.feppwebapp.entity.Currency


data class InvoiceResponseDto(
    val id: UUID,
    val createdAt: OffsetDateTime,
    val recipient: String,
    val sum: BigDecimal,
    val currency: Currency,
    val serviceFee: BigDecimal
)
