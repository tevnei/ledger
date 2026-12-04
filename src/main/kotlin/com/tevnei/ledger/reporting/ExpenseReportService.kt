package com.tevnei.ledger.reporting

import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.service.ExpenseService
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth
import java.util.EnumMap
import java.util.TreeMap

data class CategorySummary(
    val category: Category,
    val amount: BigDecimal,
    val percentage: BigDecimal
)

data class MonthlyReport(
    val month: YearMonth,
    val total: BigDecimal,
    val count: Int,
    val categories: List<CategorySummary>
)

class ExpenseReportService(
    private val service: ExpenseService
) {
    fun monthlySummary(month: YearMonth): MonthlyReport {
        val expenses = service.list().filter {
            YearMonth.from(it.date) == month
        }

        val totals = EnumMap<Category, BigDecimal>(
            Category::class.java
        )

        expenses.forEach { expense ->
            totals.merge(
                expense.category,
                expense.amount
            ) { first, second -> first + second }
        }

        val total = totals.values.fold(BigDecimal.ZERO) {
                sum, amount -> sum + amount
        }

        val categories = totals.map { (category, amount) ->
            val percentage = if (total.signum() == 0) {
                BigDecimal.ZERO
            } else {
                amount.multiply(BigDecimal("100"))
                    .divide(total, 1, RoundingMode.HALF_UP)
            }

            CategorySummary(category, amount, percentage)
        }.sortedByDescending { it.amount }

        return MonthlyReport(
            month,
            total,
            expenses.size,
            categories
        )
    }

    fun monthlyHistory(): Map<YearMonth, BigDecimal> {
        val history = TreeMap<YearMonth, BigDecimal>()

        service.list().forEach { expense ->
            history.merge(
                YearMonth.from(expense.date),
                expense.amount
            ) { first, second -> first + second }
        }

        return history
    }
}
