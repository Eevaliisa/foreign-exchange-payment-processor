package org.eeva.feppwebapp.dto

data class PagedInvoiceResponseDto (
    val content: List<InvoiceResponseDto>,
    val totalElements: Long,
    val totalPages: Int,
    val currentPage: Int,
    val pageSize: Int
)