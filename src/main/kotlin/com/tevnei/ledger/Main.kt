package com.tevnei.ledger

import com.github.ajalt.clikt.core.main
import com.tevnei.ledger.cli.LedgerCommand

fun main(args: Array<String>) {
    LedgerCommand().main(args)
}