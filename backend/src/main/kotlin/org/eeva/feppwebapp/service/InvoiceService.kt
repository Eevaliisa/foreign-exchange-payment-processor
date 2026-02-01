package org.eeva.feppwebapp.service

import java.math.BigDecimal
import java.math.RoundingMode
import org.eeva.feppwebapp.dto.CreateInvoiceRequestDto
import org.eeva.feppwebapp.dto.InvoiceResponseDto
import org.eeva.feppwebapp.dto.PagedInvoiceResponseDto
import org.eeva.feppwebapp.entity.Currency
import org.eeva.feppwebapp.entity.Invoice
import org.eeva.feppwebapp.repository.InvoiceRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class InvoiceService(
    private val invoiceRepository: InvoiceRepository
) {
    private val minimumFee = BigDecimal("5.00")
    private val feeRate = BigDecimal("0.01")

    fun calculateServiceFee(sum: BigDecimal, currency: Currency): BigDecimal =
        when (currency) {
            Currency.EUR -> BigDecimal("0.00")
            else -> {
                sum.multiply(feeRate)
                    .setScale(2, RoundingMode.HALF_UP)
                    .max(minimumFee)
            }
        }

    fun createInvoice(request: CreateInvoiceRequestDto): InvoiceResponseDto {
        require(request.recipient.isNotBlank()) { "Recipient cannot be blank" }
        require(request.invoiceSum > BigDecimal.ZERO) { "Invoice sum must be greater than zero" }
        require(request.iban.isNotBlank()) { "IBAN cannot be blank" }
        
        val serviceFee = calculateServiceFee(request.invoiceSum, request.currency)

        val invoice = Invoice(
            recipient = request.recipient.trim(),
            invoiceSum = request.invoiceSum,
            currency = request.currency,
            iban = request.iban.trim().uppercase(),
            serviceFee = serviceFee
        )

        val savedInvoice = invoiceRepository.save(invoice)
        return savedInvoice.toResponse()
    }

    fun getPagedInvoices(pageable: Pageable): PagedInvoiceResponseDto {
        val page = invoiceRepository.findAll(pageable)
        return PagedInvoiceResponseDto(
            content = page.content.map { it.toResponse() },
            totalElements = page.totalElements,
            totalPages = page.totalPages,
            currentPage = page.number,
            pageSize = page.size
        )
    }
}