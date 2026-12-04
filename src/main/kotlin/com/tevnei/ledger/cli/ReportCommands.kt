package com.tevnei.ledger.cli

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.CliktError
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.default
import com.tevnei.ledger.reporting.ExpenseReportService
import com.tevnei.ledger.service.ExpenseService
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth
import java.time.DateTimeException

private const val CATEGORY_WIDTH = 15
private const val AMOUNT_WIDTH = 10
private const val BAR_WIDTH = 20
private const val PERCENT_PER_BLOCK = 5
private const val MONEY_SCALE = 2

class SummaryCommand(
    service: ExpenseService
) : CliktCommand(name = "summary") {

    private val reports = ExpenseReportService(service)

    private val month by option("--month")
        .default(YearMonth.now().toString())

    override fun run() {
        val selectedMonth = try {
            YearMonth.parse(month)
        } catch (e: DateTimeException) {
            throw CliktError(
                "Invalid month. Use YYYY-MM.",
                cause = e
            )
        }

        val report = reports.monthlySummary(selectedMonth)

        echo("==============================================")
        echo("           LEDGER MONTHLY REPORT")
        echo("==============================================")
        echo("Month:        ${report.month}")
        echo("Total:        ${money(report.total)}")
        echo("Transactions: ${report.count}")
        echo("----------------------------------------------")

        if (report.categories.isEmpty()) {
            echo("No expenses recorded for this month.")
            return
        }

        report.categories.forEach { item ->
            echo(
                "${item.category.name.padEnd(CATEGORY_WIDTH)} " +
                        "${money(item.amount).padStart(AMOUNT_WIDTH)} " +
                        "${item.percentage}%"
            )

            val length = (
                    item.percentage.toDouble() / PERCENT_PER_BLOCK
                    ).toInt().coerceIn(1, BAR_WIDTH)

            echo(
                "[" + "#".repeat(length) +
                        "-".repeat(BAR_WIDTH - length) + "]"
            )
        }

        echo("==============================================")
    }
}

class HistoryCommand(
    service: ExpenseService
) : CliktCommand(name = "history") {

    private val reports = ExpenseReportService(service)

    override fun run() {
        val history = reports.monthlyHistory()

        if (history.isEmpty()) {
            echo("No expense history available.")
            return
        }

        val maximum = history.values.maxOrNull()
            ?: BigDecimal.ONE

        echo("==============================================")
        echo("           LEDGER MONTHLY HISTORY")
        echo("==============================================")

        history.forEach { (month, total) ->
            val length = total
                .multiply(BigDecimal(BAR_WIDTH))
                .divide(maximum, 0, RoundingMode.HALF_UP)
                .toInt()
                .coerceIn(1, BAR_WIDTH)

            echo(
                "$month | ${money(total).padStart(AMOUNT_WIDTH)} | " +
                        "#".repeat(length)
            )
        }

        echo("==============================================")
    }
}

private fun money(amount: BigDecimal): String {
    return amount.setScale(
        MONEY_SCALE, RoundingMode.HALF_UP
    ).toPlainString()
}
