package org.eeva.feppwebapp.dto

import jakarta.validation.Validation
import jakarta.validation.Validator
import java.math.BigDecimal
import org.eeva.feppwebapp.entity.Currency
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CreateInvoiceRequestDtoTest {

    private lateinit var validator: Validator

    @BeforeEach
    fun setup() {
        val factory = Validation.buildDefaultValidatorFactory()
        validator = factory.validator
    }

    @Test
    fun `valid DTO should pass validation`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.isEmpty())
    }

    @Test
    fun `recipient cannot be blank`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "recipient" })
    }

    @Test
    fun `recipient must be at least 2 characters`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "A",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "recipient" && it.message.contains("between 2 and 255") })
    }

    @Test
    fun `recipient cannot exceed 255 characters`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "A".repeat(256),
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "recipient" })
    }

    @Test
    fun `recipient must match pattern - reject special characters`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "<script>alert('xss')</script>",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "recipient" && it.message.contains("punctuation") })
    }

    @Test
    fun `recipient should accept valid punctuation`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "O'Brien & Co., Ltd.",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.none { it.propertyPath.toString() == "recipient" })
    }

    @Test
    fun `invoiceSum must be positive`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("-100.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "invoiceSum" })
    }

    @Test
    fun `invoiceSum must be at least 0_01`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("0.001"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "invoiceSum" && it.message.contains("0.01") })
    }

    @Test
    fun `invoiceSum cannot exceed maximum`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000000000.00"),
            currency = Currency.EUR,
            iban = "DE89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "invoiceSum" })
    }

    @Test
    fun `IBAN cannot be blank`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = ""
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "iban" })
    }

    @Test
    fun `IBAN must be at least 15 characters`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE8937040044"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "iban" && it.message.contains("between 15 and 34") })
    }

    @Test
    fun `IBAN cannot exceed 34 characters`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DE893704004405320130001234567890129"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "iban" })
    }

    @Test
    fun `IBAN must match pattern - start with 2 letters`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "1289370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "iban" && it.message.contains("2 letters") })
    }

    @Test
    fun `IBAN must match pattern - followed by 2 digits`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "DEAA370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.any { it.propertyPath.toString() == "iban" })
    }

    @Test
    fun `IBAN should accept lowercase letters`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "de89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.none { it.propertyPath.toString() == "iban" })
    }

    @Test
    fun `IBAN should accept mixed case`() {
        val dto = CreateInvoiceRequestDto(
            recipient = "Mari Maasikas",
            invoiceSum = BigDecimal("1000.00"),
            currency = Currency.EUR,
            iban = "De89370400440532013000"
        )

        val violations = validator.validate(dto)
        assertTrue(violations.none { it.propertyPath.toString() == "iban" })
    }
}
