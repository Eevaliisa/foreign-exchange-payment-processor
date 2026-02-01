package org.eeva.feppwebapp.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.*
import org.eeva.feppwebapp.dto.InvoiceResponseDto

@Entity
@Table(name = "invoices")
data class Invoice(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @Column(nullable = false)
    val recipient: String,

    @Column(name = "invoice_sum", nullable = false, precision = 19, scale = 2)
    val invoiceSum: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val currency: Currency,

    @Column(nullable = false)
    val iban: String,

    @Column(name = "service_fee", nullable = false, precision = 19, scale = 2)
    val serviceFee: BigDecimal
) {
    fun toResponse() = InvoiceResponseDto(
        id = id,
        createdAt = createdAt,
        recipient = recipient,
        sum = invoiceSum,
        currency = currency,
        serviceFee = serviceFee
    )
}