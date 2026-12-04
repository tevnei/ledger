package com.tevnei.ledger.cli

import com.github.ajalt.clikt.testing.test
import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.service.ExpenseService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class CliCoverageTest {

    private val service = ExpenseService()

    private fun addSample() = service.add(
        BigDecimal("35.50"),
        Category.FOOD,
        LocalDate.of(2026, 12, 4),
        "Lunch"
    )

    @Test
    fun `edit command updates an expense`() {
        val expense = addSample()

        val result = LedgerCommand(service).test(
            "edit --id ${expense.id} --amount 50.00 " +
                    "--category SHOPPING --date 2026-12-05"
        )

        assertEquals(0, result.statusCode)
        assertEquals(
            BigDecimal("50.00"),
            service.findById(expense.id)?.amount
        )
        assertEquals(
            Category.SHOPPING,
            service.findById(expense.id)?.category
        )
    }

    @ParameterizedTest
    @ValueSource(strings = [
        "--amount -10 --category FOOD --date 2026-12-04",
        "--amount 10 --category UNKNOWN --date 2026-12-04",
        "--amount 10 --category FOOD --date invalid"
    ])
    fun `edit rejects invalid values`(options: String) {
        val expense = addSample()

        val result = LedgerCommand(service).test(
            "edit --id ${expense.id} $options"
        )

        assertNotEquals(0, result.statusCode)
        assertEquals(expense, service.findById(expense.id))
    }

    @Test
    fun `edit rejects unknown expense`() {
        val result = LedgerCommand(service).test(
            "edit --id ${UUID.randomUUID()} --amount 10 " +
                    "--category FOOD --date 2026-12-04"
        )

        assertNotEquals(0, result.statusCode)
    }

    @Test
    fun `delete removes existing expense`() {
        val expense = addSample()

        val result = LedgerCommand(service).test(
            "delete --id ${expense.id}"
        )

        assertEquals(0, result.statusCode)
        assertTrue(service.list().isEmpty())
    }

    @ParameterizedTest
    @ValueSource(strings = [
        "invalid-id",
        "00000000-0000-0000-0000-000000000001"
    ])
    fun `delete rejects invalid or missing ID`(id: String) {
        val result = LedgerCommand(service).test(
            "delete --id $id"
        )

        assertNotEquals(0, result.statusCode)
    }

    @Test
    fun `list displays existing expenses`() {
        val expense = addSample()

        val result = LedgerCommand(service).test("list")

        assertEquals(0, result.statusCode)
        assertTrue(result.output.contains(expense.id.toString()))
        assertTrue(result.output.contains("35.50"))
        assertTrue(result.output.contains("Lunch"))
    }

    @Test
    fun `list filters expenses by category`() {
        addSample()

        service.add(
            BigDecimal("20.00"),
            Category.TRANSPORT
        )

        val result = LedgerCommand(service).test(
            "list --category FOOD"
        )

        assertEquals(0, result.statusCode)
        assertTrue(result.output.contains("FOOD"))
        assertTrue(!result.output.contains("TRANSPORT"))
    }

    @Test
    fun `list rejects invalid category`() {
        val result = LedgerCommand(service).test(
            "list --category UNKNOWN"
        )

        assertNotEquals(0, result.statusCode)
    }

    @Test
    fun `total displays correct amount`() {
        addSample()

        val result = LedgerCommand(service).test("total")

        assertEquals(0, result.statusCode)
        assertTrue(result.output.contains("35.50"))
    }

    @Test
    fun `add rejects invalid date`() {
        val result = LedgerCommand(service).test(
            "add --amount 10 --category FOOD --date invalid"
        )

        assertNotEquals(0, result.statusCode)
        assertTrue(service.list().isEmpty())
    }

    @Test
    fun `summary handles empty month`() {
        val result = LedgerCommand(service).test(
            "summary --month 2026-12"
        )

        assertEquals(0, result.statusCode)
        assertTrue(result.output.contains("No expenses recorded"))
    }

    @Test
    fun `history handles empty ledger`() {
        val result = LedgerCommand(service).test("history")

        assertEquals(0, result.statusCode)
        assertTrue(result.output.contains("No expense history"))
    }
}
