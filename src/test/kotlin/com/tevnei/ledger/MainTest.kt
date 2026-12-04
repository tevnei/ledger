package com.tevnei.ledger

import com.github.ajalt.clikt.testing.test
import com.tevnei.ledger.cli.LedgerCommand
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MainTest {

    @Test
    fun `application provides help information`() {
        val result = LedgerCommand().test("--help")

        assertEquals(0, result.statusCode)
        assertTrue(result.output.contains("add"))
        assertTrue(result.output.contains("list"))
        assertTrue(result.output.contains("delete"))
    }
}
