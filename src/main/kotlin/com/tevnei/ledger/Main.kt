package com.tevnei.ledger

import com.github.ajalt.clikt.core.main
import com.tevnei.ledger.cli.LedgerCommand
import com.tevnei.ledger.persistence.JsonExpenseRepository
import com.tevnei.ledger.service.ExpenseService
import java.io.IOException
import java.nio.file.Path
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    try {
        val file = Path.of(
            System.getProperty("user.home"),
            ".ledger",
            "expenses.json"
        )

        val repository = JsonExpenseRepository(file)
        val service = ExpenseService(repository)

        LedgerCommand(service).main(args)
    } catch (e: IOException) {
        System.err.println("Storage error: ${e.message}")
        exitProcess(1)
    }
}
