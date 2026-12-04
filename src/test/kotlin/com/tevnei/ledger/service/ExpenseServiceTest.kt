package com.tevnei.ledger.service

import com.tevnei.ledger.domain.Category
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class ExpenseServiceTest {

    private val service = ExpenseService()

    @Test
    fun `add expense successfully`() {
        val expense = service.add(
            BigDecimal("35.50"),
            Category.FOOD
        )

        assertEquals(expense, service.findById(expense.id))
        assertEquals(1, service.list().size)
    }

    @ParameterizedTest
    @ValueSource(strings = ["0", "-10", "12.345"])
    fun `reject invalid amounts`(amount: String) {
        assertThrows(IllegalArgumentException::class.java) {
            service.add(BigDecimal(amount), Category.FOOD)
        }

        assertTrue(service.list().isEmpty())
    }

    @Test
    fun `accept minimum positive amount`() {
        service.add(BigDecimal("0.01"), Category.FOOD)

        assertEquals(BigDecimal("0.01"), service.total())
    }

    @Test
    fun `delete existing expense`() {
        val expense = service.add(
            BigDecimal("20.00"),
            Category.FOOD
        )

        assertTrue(service.delete(expense.id))
        assertTrue(service.list().isEmpty())
    }

    @Test
    fun `delete unknown expense returns false`() {
        assertFalse(service.delete(UUID.randomUUID()))
    }

    @Test
    fun `update existing expense`() {
        val expense = service.add(
            BigDecimal("20.00"),
            Category.FOOD
        )

        val updated = service.update(
            expense.id,
            BigDecimal("30.00"),
            Category.SHOPPING,
            LocalDate.now(),
            "Updated"
        )

        assertEquals(expense.id, updated.id)
        assertEquals(BigDecimal("30.00"), updated.amount)
        assertEquals(Category.SHOPPING, updated.category)
        assertEquals(updated, service.findById(expense.id))
    }

    @Test
    fun `reject update of unknown expense`() {
        assertThrows(NoSuchElementException::class.java) {
            service.update(
                UUID.randomUUID(),
                BigDecimal("10.00"),
                Category.FOOD,
                LocalDate.now(),
                ""
            )
        }
    }

    @Test
    fun `filter expenses by category`() {
        service.add(BigDecimal("10.00"), Category.FOOD)
        service.add(BigDecimal("20.00"), Category.SHOPPING)
        service.add(BigDecimal("30.00"), Category.FOOD)

        assertEquals(
            2,
            service.filterByCategory(Category.FOOD).size
        )
    }

    @Test
    fun `calculate precise monetary total`() {
        service.add(BigDecimal("0.10"), Category.FOOD)
        service.add(BigDecimal("0.20"), Category.FOOD)

        assertEquals(BigDecimal("0.30"), service.total())
    }

    @Test
    fun `empty ledger has zero total`() {
        assertEquals(BigDecimal.ZERO, service.total())
    }

    @Test
    fun `reject excessively long note`() {
        assertThrows(IllegalArgumentException::class.java) {
            service.add(
                BigDecimal("10.00"),
                Category.FOOD,
                note = "a".repeat(201)
            )
        }
    }
}
