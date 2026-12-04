package com.tevnei.ledger.persistence

import com.tevnei.ledger.domain.Expense

interface ExpenseRepository {
    fun load(): List<Expense>
    fun save(expenses: List<Expense>)
}
