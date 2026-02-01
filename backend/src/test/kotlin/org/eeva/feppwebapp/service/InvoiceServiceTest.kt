package org.eeva.feppwebapp.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.math.BigDecimal
import org.eeva.feppwebapp.dto.CreateInvoiceRequestDto
import org.eeva.feppwebapp.entity.Currency
import org.eeva.feppwebapp.entity.Invoice
import org.eeva.feppwebapp.repository.InvoiceRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

class InvoiceServiceTest {

    private lateinit var invoiceRepository: InvoiceRepository
    private lateinit var invoiceService: InvoiceService

    @BeforeEach
    fun setup() {
        invoiceRepository = mockk()
        invoiceService = InvoiceService(invoiceRepository)
    }

    @Test
    fun `calculateServiceFee should return zero for EUR currency`() {
        val sum = BigDecimal("1000.00")
        val fee = invoiceService.calculateServiceFee(sum, Currency.EUR)
        
        assertEquals(BigDecimal("0.00"), fee)
    }

    @ParameterizedTest
    @CsvSource(
        "1000.00, USD, 10.00",
        "2000.00, GBP, 20.00",
        "1234.56, USD, 12.35",
        "999.999, GBP, 10.00",
        "1000000.00, USD, 10000.00"
    )
    fun `calculateServiceFee should return 1 percent for non-EUR currencies when above minimum`(
        sum: String,
        currency: Currency,
        expectedFee: String
    ) {
        val fee = invoiceService.calculateServiceFee(BigDecimal(sum), currency)
        assertEquals(BigDecimal(expectedFee), fee)
    }

    @ParameterizedTest
    @CsvSource(
        "100.00, USD",
        "0.01, USD",
        "250.00, GBP",
        "500.00, USD"
    )
    fun `calculateServiceFee should return minimum fee when 1 percent is below or equal to minimum`(
        sum: String,
        currency: Currency
    ) {
        val fee = invoiceService.calculateServiceFee(BigDecimal(sum), currency)
        assertEquals(BigDecimal("5.00"), fee)
    }

    @Test
    fun `calculateServiceFee should return 1 percent when just above minimum threshold`() {
        val sum = BigDecimal("500.01") // 1% = 5.0001, rounds to 5.00
        val fee = invoiceService.calculateServiceFee(sum, Currency.USD)
        
        assertEquals(BigDecimal("5.00"), fee)
    }

    @Test
    fun `createInvoice should save invoice with zero fee for EUR`() {
        val request = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val invoiceSlot = slot<Invoice>()
        every { invoiceRepository.save(capture(invoiceSlot)) } answers { firstArg() }

        invoiceService.createInvoice(request)

        verify { invoiceRepository.save(any()) }
        
        val savedInvoice = invoiceSlot.captured
        assertAll(
            { assertEquals("Mari Maasikas", savedInvoice.recipient) },
            { assertEquals(BigDecimal("1000.00"), savedInvoice.invoiceSum) },
            { assertEquals(Currency.EUR, savedInvoice.currency) },
            { assertEquals("DE89370400440532013000", savedInvoice.iban) },
            { assertEquals(BigDecimal("0.00"), savedInvoice.serviceFee) }
        )
    }

    @Test
    fun `createInvoice should save invoice with calculated fee for USD`() {
        val request = CreateInvoiceRequestDto(
            recipient = "Janne Jalakas",
            invoiceSum = BigDecimal("800.00"),
            currency = Currency.USD,
            iban = "GB29NWBK60161331926819"
        )

        val invoiceSlot = slot<Invoice>()
        every { invoiceRepository.save(capture(invoiceSlot)) } answers { firstArg() }

        invoiceService.createInvoice(request)

        verify { invoiceRepository.save(any()) }
        
        val savedInvoice = invoiceSlot.captured
        assertAll(
            { assertEquals("Janne Jalakas", savedInvoice.recipient) },
            { assertEquals(BigDecimal("800.00"), savedInvoice.invoiceSum) },
            { assertEquals(Currency.USD, savedInvoice.currency) },
            { assertEquals(BigDecimal("8.00"), savedInvoice.serviceFee) }
        )
    }

    @ParameterizedTest
    @CsvSource(
        "100.00, USD",
        "250.00, GBP"
    )
    fun `createInvoice should apply minimum fee for small amounts`(
        sum: String,
        currency: Currency
    ) {
        val request = CreateInvoiceRequestDto(
            recipient = "Test User",
            invoiceSum = BigDecimal(sum),
            currency = currency,
            iban = "FR1420041010050500013M02606"
        )

        val invoiceSlot = slot<Invoice>()
        every { invoiceRepository.save(capture(invoiceSlot)) } answers { firstArg() }

        invoiceService.createInvoice(request)

        val savedInvoice = invoiceSlot.captured
        assertEquals(BigDecimal("5.00"), savedInvoice.serviceFee)
    }

    @Test
    fun `createInvoice should return response with correct values`() {
        val request = CreateInvoiceRequestDto(
            recipient = "Test User",
            invoiceSum = BigDecimal("1500.00"),
            currency = Currency.GBP,
            iban = "ES9121000418450200051332"
        )

        val savedInvoice = Invoice(
            recipient = request.recipient,
            invoiceSum = request.invoiceSum,
            currency = request.currency,
            iban = request.iban,
            serviceFee = BigDecimal("15.00")
        )

        every { invoiceRepository.save(any()) } returns savedInvoice

        val response = invoiceService.createInvoice(request)

        assertAll(
            { assertEquals(savedInvoice.id, response.id) },
            { assertEquals(savedInvoice.createdAt, response.createdAt) },
            { assertEquals("Test User", response.recipient) },
            { assertEquals(BigDecimal("1500.00"), response.sum) },
            { assertEquals(Currency.GBP, response.currency) },
            { assertEquals(BigDecimal("15.00"), response.serviceFee) }
        )
    }

    @Test
    fun `getPagedInvoices should return paged response`() {
        val pageable = PageRequest.of(0, 20)
        val invoices = listOf(
            Invoice(
                recipient = "User 1",
                invoiceSum = BigDecimal("100.00"),
                currency = Currency.EUR,
                iban = "DE89370400440532013000",
                serviceFee = BigDecimal("0.00")
            ),
            Invoice(
                recipient = "User 2",
                invoiceSum = BigDecimal("200.00"),
                currency = Currency.USD,
                iban = "GB29NWBK60161331926819",
                serviceFee = BigDecimal("5.00")
            )
        )
        val page = PageImpl(invoices, pageable, 2)

        every { invoiceRepository.findAll(pageable) } returns page

        val response = invoiceService.getPagedInvoices(pageable)

        assertAll(
            { assertEquals(2, response.content.size) },
            { assertEquals(2, response.totalElements) },
            { assertEquals(1, response.totalPages) },
            { assertEquals(0, response.currentPage) },
            { assertEquals(20, response.pageSize) }
        )
    }

    @ParameterizedTest
    @CsvSource(
        "'', 'Recipient cannot be blank'",
        "'   ', 'Recipient cannot be blank'"
    )
    fun `createInvoice should throw exception when recipient is blank or whitespace`(
        recipient: String,
        expectedMessage: String
    ) {
        val request = CreateInvoiceRequestDto(
            recipient = recipient,
            invoiceSum = BigDecimal("100.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val exception = assertThrows<IllegalArgumentException> {
            invoiceService.createInvoice(request)
        }

        assertEquals(expectedMessage, exception.message)
    }

    @ParameterizedTest
    @CsvSource(
        "0.00",
        "-100.00"
    )
    fun `createInvoice should throw exception when invoice sum is zero or negative`(sum: String) {
        val request = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal(sum),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val exception = assertThrows<IllegalArgumentException> {
            invoiceService.createInvoice(request)
        }

        assertEquals("Invoice sum must be greater than zero", exception.message)
    }

    @ParameterizedTest
    @CsvSource(
        "''",
        "'   '"
    )
    fun `createInvoice should throw exception when IBAN is blank or whitespace`(iban: String) {
        val request = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("100.00"),
            currency = Currency.EUR,
            iban = iban
        )

        val exception = assertThrows<IllegalArgumentException> {
            invoiceService.createInvoice(request)
        }

        assertEquals("IBAN cannot be blank", exception.message)
    }

    @Test
    fun `createInvoice should trim recipient and uppercase IBAN`() {
        val request = CreateInvoiceRequestDto(
            recipient = "  Mari Maasikas  ",
            invoiceSum = BigDecimal("100.00"),
            currency = Currency.EUR,
            iban = "de89370400440532013000"
        )

        val invoiceSlot = slot<Invoice>()
        every { invoiceRepository.save(capture(invoiceSlot)) } answers { firstArg() }

        invoiceService.createInvoice(request)

        val savedInvoice = invoiceSlot.captured
        assertAll(
            { assertEquals("Mari Maasikas", savedInvoice.recipient) },
            { assertEquals("DE89370400440532013000", savedInvoice.iban) }
        )
    }
}
