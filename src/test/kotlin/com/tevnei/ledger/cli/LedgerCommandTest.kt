package com.tevnei.ledger.cli

import com.github.ajalt.clikt.testing.test
import com.tevnei.ledger.service.ExpenseService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class LedgerCommandTest {

    @Test
    fun `add command creates an expense`() {
        val service = ExpenseService()

        val result = LedgerCommand(service).test(
            "add --amount 35.50 --category FOOD"
        )

        assertEquals(0, result.statusCode)
        assertEquals(1, service.list().size)
        assertEquals(
            BigDecimal("35.50"),
            service.total()
        )
    }

    @Test
    fun `negative amount is rejected`() {
        val service = ExpenseService()

        val result = LedgerCommand(service).test(
            "add --amount -10 --category FOOD"
        )

        assertNotEquals(0, result.statusCode)
        assertTrue(service.list().isEmpty())
    }

    @Test
    fun `missing required argument is rejected`() {
        val result = LedgerCommand().test(
            "add --amount 20"
        )

        assertNotEquals(0, result.statusCode)
    }

    @Test
    fun `invalid category is rejected`() {
        val result = LedgerCommand().test(
            "add --amount 20 --category UNKNOWN"
        )

        assertNotEquals(0, result.statusCode)
    }

    @Test
    fun `empty ledger displays message`() {
        val result = LedgerCommand().test("list")

        assertEquals(0, result.statusCode)
        assertTrue(
            result.output.contains("No expenses found.")
        )
    }

    @Test
    fun `unknown command is rejected`() {
        val result = LedgerCommand().test("unknown")

        assertNotEquals(0, result.statusCode)
    }
}
