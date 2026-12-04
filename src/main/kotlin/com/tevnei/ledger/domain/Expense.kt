package com.tevnei.ledger.domain

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
private const val MAX_NOTE_LENGTH = 200

data class Expense(
    val id: UUID = UUID.randomUUID(),
    val amount: BigDecimal,
    val category: Category,
    val date: LocalDate = LocalDate.now(),
    val note: String = ""
) {
    init {
        require(amount > BigDecimal.ZERO) {
            "Amount must be greater than zero."
        }

        require(amount.stripTrailingZeros().scale() <= 2) {
            "Amount must have at most two decimal places."
        }

        require(note.length <= MAX_NOTE_LENGTH) {
            "Note must not exceed 200 characters."
        }
    }
}
