package org.eeva.feppwebapp.rest

import jakarta.validation.Valid
import org.eeva.feppwebapp.dto.CreateInvoiceRequestDto
import org.eeva.feppwebapp.dto.InvoiceResponseDto
import org.eeva.feppwebapp.dto.PagedInvoiceResponseDto
import org.eeva.feppwebapp.service.InvoiceService
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/invoices")
class InvoiceController(
    private val invoiceService: InvoiceService
) {
    @PostMapping
    fun createInvoice(
        @Valid @RequestBody request: CreateInvoiceRequestDto
    ): ResponseEntity<InvoiceResponseDto> {
        val invoice = invoiceService.createInvoice(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(invoice)
    }

    @GetMapping
    fun getPagedInvoices(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<PagedInvoiceResponseDto> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        val pagedResult = invoiceService.getPagedInvoices(pageable)
        return ResponseEntity.ok(pagedResult)
    }
}