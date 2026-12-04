package com.tevnei.ledger.persistence

import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.domain.Expense
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.io.IOException
import java.math.BigDecimal
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate

class JsonValidationTest {

    @TempDir
    lateinit var tempDir: Path

    private fun sample() = Expense(
        amount = BigDecimal("35.50"),
        category = Category.FOOD,
        date = LocalDate.of(2026, 12, 4),
        note = "Lunch"
    )

    @ParameterizedTest
    @ValueSource(strings = [
        "[] invalid",
        "[{}]",
        "[null]",
        "[123]",
        "null"
    ])
    fun `invalid JSON structures are rejected`(json: String) {
        val file = tempDir.resolve("expenses.json")
        Files.writeString(file, json)

        val repository = JsonExpenseRepository(file)

        assertThrows(IOException::class.java) {
            repository.load()
        }
    }

    @Test
    fun `duplicate expense IDs are rejected`() {
        val repository = JsonExpenseRepository(
            tempDir.resolve("expenses.json")
        )

        val expense = sample()
        repository.save(listOf(expense, expense))

        assertThrows(IOException::class.java) {
            repository.load()
        }
    }

    @Test
    fun `invalid stored date is rejected`() {
        val file = tempDir.resolve("expenses.json")
        val repository = JsonExpenseRepository(file)

        repository.save(listOf(sample()))

        val invalid = Files.readString(file)
            .replace("2026-12-04", "invalid-date")

        Files.writeString(file, invalid)

        assertThrows(IOException::class.java) {
            repository.load()
        }
    }

    @Test
    fun `invalid stored amount is rejected`() {
        val file = tempDir.resolve("expenses.json")
        val repository = JsonExpenseRepository(file)

        repository.save(listOf(sample()))

        val invalid = Files.readString(file)
            .replace("35.50", "invalid-amount")

        Files.writeString(file, invalid)

        assertThrows(IOException::class.java) {
            repository.load()
        }
    }
}
