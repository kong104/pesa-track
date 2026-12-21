package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType(val label: String) {
    INCOME("Income"),
    EXPENSE("Expense")
}

enum class TransactionCategory(val label: String) {
    FOOD("Food"),
    TRANSPORT("Transport"),
    WIFI("WiFi"),
    BUSINESS("Business"),
    AIRTIME("Airtime");

    companion object {
        fun fromStored(value: String): TransactionCategory =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: BUSINESS
    }
}

enum class DateFilter(val label: String) {
    ALL("All"),
    TODAY("Today"),
    WEEK("This Week"),
    MONTH("This Month")
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String, // "INCOME" or "EXPENSE"
    val amount: Double,
    val category: String, // TransactionCategory.name
    val note: String,
    val dateIso: String, // "yyyy-MM-dd"
    val source: String = "MANUAL", // "MANUAL" or "MPESA"
    val mpesaRef: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val transactionType: TransactionType
        get() = if (type.equals(TransactionType.INCOME.name, ignoreCase = true)) {
            TransactionType.INCOME
        } else {
            TransactionType.EXPENSE
        }

    val transactionCategory: TransactionCategory
        get() = TransactionCategory.fromStored(category)

    val isMpesa: Boolean
        get() = source.equals("MPESA", ignoreCase = true)
}

data class DayChartPoint(
    val dateIso: String,
    val shortDayLabel: String,
    val displayDate: String,
    val income: Double,
    val expense: Double,
    val isToday: Boolean
)

data class DashboardSummary(
    val totalBalance: Double = 0.0,
    val totalIncomeAllTime: Double = 0.0,
    val totalExpenseAllTime: Double = 0.0,
    val incomeToday: Double = 0.0,
    val expenseToday: Double = 0.0,
    val incomeThisMonth: Double = 0.0,
    val expenseThisMonth: Double = 0.0,
    val balanceThisMonth: Double = 0.0,
    val transactionCount: Int = 0
)
