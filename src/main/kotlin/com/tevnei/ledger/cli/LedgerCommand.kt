package com.tevnei.ledger.cli

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.core.UsageError
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.options.default
import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.service.ExpenseService
import java.time.LocalDate
import java.util.UUID

class LedgerCommand(
    service: ExpenseService = ExpenseService()
) : CliktCommand(name = "ledger") {

    init {
        subcommands(
            AddCommand(service),
            ListCommand(service),
            DeleteCommand(service),
            EditCommand(service),
            TotalCommand(service)
        )
    }

    override fun run() = Unit
}

private class AddCommand(
    private val service: ExpenseService
) : CliktCommand(name = "add") {

    private val amount by option("--amount").required()
    private val category by option("--category").required()
    private val date by option("--date")
        .default(LocalDate.now().toString())
    private val note by option("--note").default("")

    override fun run() {
        try {
            val expense = service.add(
                amount.toBigDecimal(),
                Category.valueOf(category.uppercase()),
                LocalDate.parse(date),
                note
            )

            echo("Expense added successfully.")
            echo("ID: ${expense.id}")
        } catch (e: IllegalArgumentException) {
            throw UsageError(e.message ?: "Invalid input")
        } catch (e: java.time.DateTimeException) {
            throw UsageError("Invalid date. Use YYYY-MM-DD.")
        }
    }
}

private class ListCommand(
    private val service: ExpenseService
) : CliktCommand(name = "list") {

    private val category by option("--category")

    override fun run() {
        val expenses = try {
            category?.let {
                service.filterByCategory(
                    Category.valueOf(it.uppercase())
                )
            } ?: service.list()
        } catch (e: IllegalArgumentException) {
            throw UsageError("Invalid category.")
        }

        if (expenses.isEmpty()) {
            echo("No expenses found.")
            return
        }

        expenses.forEach {
            echo(
                "${it.id} | ${it.date} | " +
                        "${it.category} | ${it.amount} | ${it.note}"
            )
        }
    }
}

private class DeleteCommand(
    private val service: ExpenseService
) : CliktCommand(name = "delete") {

    private val id by option("--id").required()

    override fun run() {
        val uuid = try {
            UUID.fromString(id)
        } catch (e: IllegalArgumentException) {
            throw UsageError("Invalid expense ID.")
        }

        if (service.delete(uuid)) {
            echo("Expense deleted successfully.")
        } else {
            throw UsageError("Expense not found.")
        }
    }
}

private class EditCommand(
    private val service: ExpenseService
) : CliktCommand(name = "edit") {

    private val id by option("--id").required()
    private val amount by option("--amount").required()
    private val category by option("--category").required()
    private val date by option("--date").required()
    private val note by option("--note").default("")

    override fun run() {
        try {
            service.update(
                UUID.fromString(id),
                amount.toBigDecimal(),
                Category.valueOf(category.uppercase()),
                LocalDate.parse(date),
                note
            )
            echo("Expense updated successfully.")
        } catch (e: IllegalArgumentException) {
            throw UsageError(e.message ?: "Invalid input")
        } catch (e: NoSuchElementException) {
            throw UsageError("Expense not found.")
        } catch (e: java.time.DateTimeException) {
            throw UsageError("Invalid date. Use YYYY-MM-DD.")
        }
    }
}

private class TotalCommand(
    private val service: ExpenseService
) : CliktCommand(name = "total") {

    override fun run() {
        echo("Total: ${service.total()}")
    }
}