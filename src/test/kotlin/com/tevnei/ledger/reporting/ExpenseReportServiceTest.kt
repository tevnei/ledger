package com.tevnei.ledger.reporting

import com.github.ajalt.clikt.testing.test
import com.tevnei.ledger.cli.LedgerCommand
import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.service.ExpenseService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class ExpenseReportServiceTest {

    private val service = ExpenseService()
    private val reports = ExpenseReportService(service)

    private fun add(
        amount: String,
        category: Category,
        date: String
    ) {
        service.add(
            BigDecimal(amount),
            category,
            LocalDate.parse(date)
        )
    }

    @Test
    fun `monthly total excludes other months`() {
        add("30.00", Category.FOOD, "2026-12-01")
        add("20.00", Category.TRANSPORT, "2026-12-02")
        add("100.00", Category.OTHER, "2026-11-01")

        val report = reports.monthlySummary(
            YearMonth.of(2026, 12)
        )

        assertEquals(BigDecimal("50.00"), report.total)
        assertEquals(2, report.count)
    }

    @Test
    fun `expenses are grouped by category`() {
        add("20.00", Category.FOOD, "2026-12-01")
        add("30.00", Category.FOOD, "2026-12-02")

        val report = reports.monthlySummary(
            YearMonth.of(2026, 12)
        )

        assertEquals(1, report.categories.size)
        assertEquals(
            BigDecimal("50.00"),
            report.categories.first().amount
        )
    }

    @Test
    fun `category percentage is calculated correctly`() {
        add("75.00", Category.FOOD, "2026-12-01")
        add("25.00", Category.TRANSPORT, "2026-12-02")

        val report = reports.monthlySummary(
            YearMonth.of(2026, 12)
        )

        assertEquals(
            BigDecimal("75.0"),
            report.categories.first().percentage
        )
    }

    @Test
    fun `empty month produces empty report`() {
        val report = reports.monthlySummary(
            YearMonth.of(2026, 12)
        )

        assertEquals(BigDecimal.ZERO, report.total)
        assertEquals(0, report.count)
        assertTrue(report.categories.isEmpty())
    }

    @Test
    fun `history is sorted chronologically`() {
        add("30.00", Category.FOOD, "2026-12-01")
        add("10.00", Category.FOOD, "2026-10-01")
        add("20.00", Category.FOOD, "2026-11-01")

        assertEquals(
            listOf(
                YearMonth.of(2026, 10),
                YearMonth.of(2026, 11),
                YearMonth.of(2026, 12)
            ),
            reports.monthlyHistory().keys.toList()
        )
    }

    @Test
    fun `history aggregates monthly expenses`() {
        add("10.00", Category.FOOD, "2026-12-01")
        add("20.00", Category.OTHER, "2026-12-02")

        assertEquals(
            BigDecimal("30.00"),
            reports.monthlyHistory()[YearMonth.of(2026, 12)]
        )
    }

    @Test
    fun `summary command displays monthly total`() {
        add("50.00", Category.FOOD, "2026-12-01")

        val result = LedgerCommand(service).test(
            "summary --month 2026-12"
        )

        assertEquals(0, result.statusCode)
        assertTrue(result.output.contains("50.00"))
    }

    @Test
    fun `invalid month is rejected`() {
        val result = LedgerCommand(service).test(
            "summary --month invalid"
        )

        assertNotEquals(0, result.statusCode)
    }

    @Test
    fun `history command displays recorded month`() {
        add("50.00", Category.FOOD, "2026-12-01")

        val result = LedgerCommand(service).test("history")

        assertEquals(0, result.statusCode)
        assertTrue(result.output.contains("2026-12"))
        assertTrue(result.output.contains("50.00"))
    }
}
