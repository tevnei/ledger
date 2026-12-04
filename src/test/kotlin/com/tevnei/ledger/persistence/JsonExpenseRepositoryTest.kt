package com.tevnei.ledger.persistence

import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.domain.Expense
import com.tevnei.ledger.service.ExpenseService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.IOException
import java.math.BigDecimal
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate

class JsonExpenseRepositoryTest {

    @TempDir
    lateinit var tempDir: Path

    private fun repository(): JsonExpenseRepository {
        return JsonExpenseRepository(
            tempDir.resolve("expenses.json")
        )
    }

    @Test
    fun `missing file returns empty list`() {
        assertTrue(repository().load().isEmpty())
    }

    @Test
    fun `expenses survive saving and loading`() {
        val expense = Expense(
            amount = BigDecimal("35.50"),
            category = Category.FOOD,
            date = LocalDate.of(2026, 12, 4),
            note = "Lunch"
        )

        repository().save(listOf(expense))

        assertEquals(
            listOf(expense),
            repository().load()
        )
    }

    @Test
    fun `new service loads existing expenses`() {
        val service = ExpenseService(repository())

        service.add(
            BigDecimal("20.50"),
            Category.TRANSPORT
        )

        val restarted = ExpenseService(repository())

        assertEquals(1, restarted.list().size)
        assertEquals(
            BigDecimal("20.50"),
            restarted.total()
        )
    }

    @Test
    fun `deletion is persisted`() {
        val service = ExpenseService(repository())

        val expense = service.add(
            BigDecimal("10.00"),
            Category.FOOD
        )

        service.delete(expense.id)

        val restarted = ExpenseService(repository())
        assertTrue(restarted.list().isEmpty())
    }

    @Test
    fun `updates are persisted`() {
        val service = ExpenseService(repository())

        val expense = service.add(
            BigDecimal("10.00"),
            Category.FOOD
        )

        service.update(
            expense.id,
            BigDecimal("25.00"),
            Category.SHOPPING,
            expense.date,
            "Updated"
        )

        val restarted = ExpenseService(repository())
        val updated = restarted.findById(expense.id)

        assertNotNull(updated)
        assertEquals(
            BigDecimal("25.00"),
            updated!!.amount
        )
        assertEquals(Category.SHOPPING, updated.category)
        assertEquals("Updated", updated.note)
    }

    @Test
    fun `invalid JSON is rejected`() {
        Files.writeString(
            tempDir.resolve("expenses.json"),
            "invalid json"
        )

        assertThrows(IOException::class.java) {
            repository().load()
        }
    }

    @Test
    fun `failed save does not change service state`() {
        val failingRepository = object : ExpenseRepository {
            override fun load(): List<Expense> {
                return emptyList()
            }

            override fun save(expenses: List<Expense>) {
                throw IOException("Simulated storage failure")
            }
        }

        val service = ExpenseService(failingRepository)

        assertThrows(IOException::class.java) {
            service.add(
                BigDecimal("10.00"),
                Category.FOOD
            )
        }

        assertTrue(service.list().isEmpty())
    }
}
