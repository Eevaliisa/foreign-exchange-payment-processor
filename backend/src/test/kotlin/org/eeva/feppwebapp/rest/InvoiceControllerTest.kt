package org.eeva.feppwebapp.rest

import com.fasterxml.jackson.databind.ObjectMapper
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.*
import org.eeva.feppwebapp.dto.CreateInvoiceRequestDto
import org.eeva.feppwebapp.dto.InvoiceResponseDto
import org.eeva.feppwebapp.dto.PagedInvoiceResponseDto
import org.eeva.feppwebapp.entity.Currency
import org.eeva.feppwebapp.exception.GlobalExceptionHandler
import org.eeva.feppwebapp.service.InvoiceService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.data.domain.Pageable
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class InvoiceControllerTest {

    private lateinit var mockMvc: MockMvc
    private lateinit var invoiceService: InvoiceService
    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        invoiceService = mockk()
        objectMapper = ObjectMapper().findAndRegisterModules()
        mockMvc = MockMvcBuilders
            .standaloneSetup(InvoiceController(invoiceService))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `createInvoice should return 201 with valid request`() {
        val request = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val response = InvoiceResponseDto(
            id = UUID.randomUUID(),
            createdAt = OffsetDateTime.now(),
            recipient = "Mari Maasikas",
            sum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            serviceFee = BigDecimal("0.00")
        )

        every { invoiceService.createInvoice(any()) } returns response

        mockMvc.perform(
            post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.recipient").value("Mari Maasikas"))
            .andExpect(jsonPath("$.sum").value(1000.00))
            .andExpect(jsonPath("$.currency").value("EUR"))
            .andExpect(jsonPath("$.serviceFee").value(0.00))

        verify { invoiceService.createInvoice(any()) }
    }

    @Test
    fun `createInvoice should return 400 when recipient is blank`() {
        val request = mapOf(
            "recipient" to "",
            "invoiceSum" to 1000.00,
            "currency" to "EUR",
            "iban" to "DE89370400440532013000"
        )

        mockMvc.perform(
            post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.errors").isArray)
    }

    @Test
    fun `createInvoice should return 400 when recipient is too short`() {
        val request = mapOf(
            "recipient" to "A",
            "invoiceSum" to 1000.00,
            "currency" to "EUR",
            "iban" to "DE89370400440532013000"
        )

        mockMvc.perform(
            post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[?(@.field == 'recipient')]").exists())
    }

    @Test
    fun `createInvoice should return 400 when recipient contains invalid characters`() {
        val request = mapOf(
            "recipient" to "<script>alert('xss')</script>",
            "invoiceSum" to 1000.00,
            "currency" to "EUR",
            "iban" to "DE89370400440532013000"
        )

        mockMvc.perform(
            post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[?(@.field == 'recipient')]").exists())
    }

    @Test
    fun `createInvoice should return 400 when invoiceSum is zero`() {
        val request = mapOf(
            "recipient" to "Mari Maasikas",
            "invoiceSum" to 0,
            "currency" to "EUR",
            "iban" to "DE89370400440532013000"
        )

        mockMvc.perform(
            post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[?(@.field == 'invoiceSum')]").exists())
    }

    @Test
    fun `createInvoice should return 400 when invoiceSum is negative`() {
        val request = mapOf(
            "recipient" to "Mari Maasikas",
            "invoiceSum" to -100.00,
            "currency" to "EUR",
            "iban" to "DE89370400440532013000"
        )

        mockMvc.perform(
            post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[?(@.field == 'invoiceSum')]").exists())
    }

    @Test
    fun `createInvoice should return 400 when IBAN is invalid format`() {
        val request = mapOf(
            "recipient" to "Mari Maasikas",
            "invoiceSum" to 1000.00,
            "currency" to "EUR",
            "iban" to "INVALID"
        )

        mockMvc.perform(
            post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors[?(@.field == 'iban')]").exists())
    }

    @Test
    fun `createInvoice should accept lowercase IBAN`() {
        val request = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "de89370400440532013000"
        )

        val response = InvoiceResponseDto(
            id = UUID.randomUUID(),
            createdAt = OffsetDateTime.now(),
            recipient = "Mari Maasikas",
            sum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            serviceFee = BigDecimal("0.00")
        )

        every { invoiceService.createInvoice(any()) } returns response

        mockMvc.perform(
            post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
    }

    @Test
    fun `getPagedInvoices should return 200 with default pagination`() {
        val pagedResponse = PagedInvoiceResponseDto(
            content = emptyList(),
            totalElements = 0,
            totalPages = 0,
            currentPage = 0,
            pageSize = 20
        )

        every { invoiceService.getPagedInvoices(any<Pageable>()) } returns pagedResponse

        mockMvc.perform(get("/api/invoices"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content").isArray)
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.currentPage").value(0))
            .andExpect(jsonPath("$.pageSize").value(20))
    }

    @Test
    fun `getPagedInvoices should accept custom page and size parameters`() {
        val pagedResponse = PagedInvoiceResponseDto(
            content = emptyList(),
            totalElements = 0,
            totalPages = 0,
            currentPage = 2,
            pageSize = 10
        )

        every { invoiceService.getPagedInvoices(any<Pageable>()) } returns pagedResponse

        mockMvc.perform(
            get("/api/invoices")
                .param("page", "2")
                .param("size", "10")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.currentPage").value(2))
            .andExpect(jsonPath("$.pageSize").value(10))
    }
}
