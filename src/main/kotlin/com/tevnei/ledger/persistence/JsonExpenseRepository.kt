package com.tevnei.ledger.persistence

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.Strictness
import com.tevnei.ledger.domain.Category
import com.tevnei.ledger.domain.Expense
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.AtomicMoveNotSupportedException
import java.time.LocalDate
import java.util.UUID
import com.google.gson.JsonParseException
import java.time.DateTimeException

class JsonExpenseRepository(
    private val file: Path
) : ExpenseRepository {

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .setStrictness(Strictness.STRICT)
        .create()

    override fun load(): List<Expense> {
        if (Files.notExists(file)) {
            return emptyList()
        }

        try {
            val array = Files.newBufferedReader(file).use {
                gson.fromJson(it, JsonArray::class.java)
                    ?: throw IOException("Empty expense file.")
            }

            val expenses = array.map { element ->
                val obj = element.asJsonObject
                val fields = listOf(
                    "id", "amount", "category", "date", "note"
                )

                require(fields.all { field ->
                    val value = obj.get(field)
                    value != null &&
                            value.isJsonPrimitive &&
                            value.asJsonPrimitive.isString
                }) {
                    "Missing or invalid expense fields."
                }
                Expense(
                    id = UUID.fromString(obj.get("id").asString),
                    amount = obj.get("amount").asString.toBigDecimal(),
                    category = Category.valueOf(
                        obj.get("category").asString
                    ),
                    date = LocalDate.parse(obj.get("date").asString),
                    note = obj.get("note").asString
                )
            }

            require(expenses.map { it.id }.toSet().size == expenses.size) {
                "Duplicate expense IDs."
            }

            return expenses
        } catch (e: JsonParseException) {
            throw IOException("Invalid JSON data: $file", e)
        } catch (e: IllegalArgumentException) {
            throw IOException("Invalid expense data: $file", e)
        } catch (e: DateTimeException) {
            throw IOException("Invalid expense date: $file", e)
        } catch (e: IllegalStateException) {
            throw IOException("Invalid JSON structure: $file", e)
        }
    }

    override fun save(expenses: List<Expense>) {
        val array = JsonArray()

        expenses.forEach { expense ->
            val obj = JsonObject().apply {
                addProperty("id", expense.id.toString())
                addProperty("amount", expense.amount.toPlainString())
                addProperty("category", expense.category.name)
                addProperty("date", expense.date.toString())
                addProperty("note", expense.note)
            }

            array.add(obj)
        }

        val target = file.toAbsolutePath()
        Files.createDirectories(target.parent)

        val temp = Files.createTempFile(
            target.parent, "expenses-", ".tmp"
        )

        try {
            Files.newBufferedWriter(temp).use {
                gson.toJson(array, it)
            }

            try {
                Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                )
            } catch (e: AtomicMoveNotSupportedException) {
                try {
                    Files.move(
                        temp,
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                    )
                } catch (fallbackError: IOException) {
                    fallbackError.addSuppressed(e)
                    throw fallbackError
                }
            }
        } finally {
            Files.deleteIfExists(temp)
        }
    }
}
