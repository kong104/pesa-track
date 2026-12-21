package com.example.domain

import com.example.data.DashboardSummary
import com.example.data.TransactionCategory
import com.example.data.TransactionEntity
import com.example.data.TransactionType

object ReportExporter {
    fun buildTxtReport(
        transactions: List<TransactionEntity>,
        summary: DashboardSummary
    ): String {
        val sb = StringBuilder()
        sb.appendLine("====================================================")
        sb.appendLine("              PESATRACK BUSINESS REPORT             ")
        sb.appendLine("====================================================")
        sb.appendLine("Generated: ${DateUtils.formatTimestampNow()}")
        sb.appendLine("Currency : Kenyan Shillings (KSh)")
        sb.appendLine("Entries  : ${transactions.size}")
        sb.appendLine()
        sb.appendLine("SUMMARY")
        sb.appendLine("----------------------------------------------------")
        sb.appendLine("Total Balance      : ${CurrencyFormatter.formatPlainKsh(summary.totalBalance)}")
        sb.appendLine("All-Time Income    : ${CurrencyFormatter.formatPlainKsh(summary.totalIncomeAllTime)}")
        sb.appendLine("All-Time Expense   : ${CurrencyFormatter.formatPlainKsh(summary.totalExpenseAllTime)}")
        sb.appendLine("Income Today       : ${CurrencyFormatter.formatPlainKsh(summary.incomeToday)}")
        sb.appendLine("Expense Today      : ${CurrencyFormatter.formatPlainKsh(summary.expenseToday)}")
        sb.appendLine("Balance This Month : ${CurrencyFormatter.formatPlainKsh(summary.balanceThisMonth)}")
        sb.appendLine()
        sb.appendLine("CATEGORY BREAKDOWN (ALL TIME)")
        sb.appendLine("----------------------------------------------------")
        TransactionCategory.entries.forEach { cat ->
            val catIncome = transactions
                .filter { it.transactionCategory == cat && it.transactionType == TransactionType.INCOME }
                .sumOf { it.amount }
            val catExpense = transactions
                .filter { it.transactionCategory == cat && it.transactionType == TransactionType.EXPENSE }
                .sumOf { it.amount }
            if (catIncome > 0 || catExpense > 0) {
                sb.appendLine(
                    String.format(
                        "%-12s | In: %-16s | Out: %s",
                        cat.label,
                        CurrencyFormatter.formatPlainKsh(catIncome),
                        CurrencyFormatter.formatPlainKsh(catExpense)
                    )
                )
            }
        }
        sb.appendLine()
        sb.appendLine("ALL TRANSACTIONS")
        sb.appendLine("----------------------------------------------------")
        if (transactions.isEmpty()) {
            sb.appendLine("No transactions recorded yet.")
        } else {
            transactions.forEachIndexed { index, tx ->
                val sign = if (tx.transactionType == TransactionType.INCOME) "+" else "-"
                val sourceTag = if (tx.isMpesa) {
                    if (!tx.mpesaRef.isNullOrBlank()) " [M-Pesa: ${tx.mpesaRef}]" else " [M-Pesa]"
                } else {
                    ""
                }
                val noteDisplay = tx.note.ifBlank { tx.transactionCategory.label }
                sb.appendLine(
                    "${index + 1}. ${tx.dateIso} | ${tx.transactionType.label.uppercase()} | " +
                        "${tx.transactionCategory.label} | $sign${CurrencyFormatter.formatPlainKsh(tx.amount)}"
                )
                sb.appendLine("   Note: $noteDisplay$sourceTag")
            }
        }
        sb.appendLine("====================================================")
        return sb.toString()
    }

    fun defaultFileName(): String = "pesatrack-report-${DateUtils.todayIso()}.txt"
}
