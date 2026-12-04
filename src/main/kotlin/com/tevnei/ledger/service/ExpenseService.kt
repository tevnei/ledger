package com.tevnei.ledger.service

import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.domain.Expense
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class ExpenseService {

    private val expenses = LinkedHashMap<UUID, Expense>()

    fun add(
        amount: BigDecimal,
        category: Category,
        date: LocalDate = LocalDate.now(),
        note: String = ""
    ): Expense {
        val expense = Expense(
            amount = amount,
            category = category,
            date = date,
            note = note
        )

        expenses[expense.id] = expense
        return expense
    }

    fun findById(id: UUID): Expense? {
        return expenses[id]
    }

    fun list(): List<Expense> {
        return expenses.values.toList()
    }

    fun delete(id: UUID): Boolean {
        return expenses.remove(id) != null
    }

    fun update(
        id: UUID,
        amount: BigDecimal,
        category: Category,
        date: LocalDate,
        note: String
    ): Expense {
        val existing = expenses[id]
            ?: throw NoSuchElementException(
                "Expense not found: $id"
            )

        val updated = existing.copy(
            amount = amount,
            category = category,
            date = date,
            note = note
        )

        expenses[id] = updated
        return updated
    }

    fun filterByCategory(category: Category): List<Expense> {
        return expenses.values.filter {
            it.category == category
        }
    }

    fun total(): BigDecimal {
        return expenses.values.fold(BigDecimal.ZERO) {
                sum, expense -> sum + expense.amount
        }
    }
}