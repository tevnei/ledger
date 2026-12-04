package com.tevnei.ledger

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class MainTest {

    @Test
    fun `application prints welcome message`() {
        val originalOut = System.out
        val output = ByteArrayOutputStream()

        try {
            System.setOut(PrintStream(output))
            main()

            assertEquals(
                "Welcome to Ledger",
                output.toString().trim()
            )
        } finally {
            System.setOut(originalOut)
        }
    }
}