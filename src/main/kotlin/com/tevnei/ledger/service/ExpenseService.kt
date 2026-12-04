package com.tevnei.ledger.service

import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.domain.Expense
import com.tevnei.ledger.persistence.ExpenseRepository
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class ExpenseService(
    private val repository: ExpenseRepository? = null
) {
    private val expenses = LinkedHashMap<UUID, Expense>()

    init {
        repository?.load()?.forEach {
            expenses[it.id] = it
        }
    }

    private fun applyChanges(
        updated: LinkedHashMap<UUID, Expense>
    ) {
        repository?.save(updated.values.toList())
        expenses.clear()
        expenses.putAll(updated)
    }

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

        val updated = LinkedHashMap(expenses)
        updated[expense.id] = expense
        applyChanges(updated)

        return expense
    }

    fun findById(id: UUID): Expense? {
        return expenses[id]
    }

    fun list(): List<Expense> {
        return expenses.values.toList()
    }

    fun delete(id: UUID): Boolean {
        if (!expenses.containsKey(id)) {
            return false
        }

        val updated = LinkedHashMap(expenses)
        updated.remove(id)
        applyChanges(updated)

        return true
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

        val expense = existing.copy(
            amount = amount,
            category = category,
            date = date,
            note = note
        )

        val updated = LinkedHashMap(expenses)
        updated[id] = expense
        applyChanges(updated)

        return expense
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
