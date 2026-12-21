package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DashboardSummary
import com.example.data.DateFilter
import com.example.data.DayChartPoint
import com.example.data.TransactionCategory
import com.example.data.TransactionEntity
import com.example.data.TransactionRepository
import com.example.data.TransactionType
import com.example.domain.DateUtils
import com.example.domain.ReportExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MoneyTrackerUiState(
    val allTransactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val selectedFilter: DateFilter = DateFilter.ALL,
    val summary: DashboardSummary = DashboardSummary(),
    val chartPoints: List<DayChartPoint> = emptyList(),
    val hasChartActivity: Boolean = false
)

class MainViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(DateFilter.ALL)
    private var lastDeleted: TransactionEntity? = null

    val uiState: StateFlow<MoneyTrackerUiState> = combine(
        repository.allTransactions,
        selectedFilter
    ) { transactions, filter ->
        val today = DateUtils.todayIso()
        val totalIncome = transactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val totalExpense = transactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val incomeToday = transactions
            .filter { it.dateIso == today && it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val expenseToday = transactions
            .filter { it.dateIso == today && it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val incomeMonth = transactions
            .filter { DateUtils.isInCurrentMonth(it.dateIso) && it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val expenseMonth = transactions
            .filter { DateUtils.isInCurrentMonth(it.dateIso) && it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val summary = DashboardSummary(
            totalBalance = totalIncome - totalExpense,
            totalIncomeAllTime = totalIncome,
            totalExpenseAllTime = totalExpense,
            incomeToday = incomeToday,
            expenseToday = expenseToday,
            incomeThisMonth = incomeMonth,
            expenseThisMonth = expenseMonth,
            balanceThisMonth = incomeMonth - expenseMonth,
            transactionCount = transactions.size
        )

        val filtered = when (filter) {
            DateFilter.ALL -> transactions
            DateFilter.TODAY -> transactions.filter { it.dateIso == today }
            DateFilter.WEEK -> transactions.filter { DateUtils.isInCurrentWeek(it.dateIso) }
            DateFilter.MONTH -> transactions.filter { DateUtils.isInCurrentMonth(it.dateIso) }
        }

        val chartPoints = DateUtils.lastSevenDaysIso().map { (iso, shortDay, displayDate) ->
            val dayIncome = transactions
                .filter { it.dateIso == iso && it.transactionType == TransactionType.INCOME }
                .sumOf { it.amount }
            val dayExpense = transactions
                .filter { it.dateIso == iso && it.transactionType == TransactionType.EXPENSE }
                .sumOf { it.amount }
            DayChartPoint(
                dateIso = iso,
                shortDayLabel = if (iso == today) "Today" else shortDay,
                displayDate = displayDate,
                income = dayIncome,
                expense = dayExpense,
                isToday = iso == today
            )
        }

        MoneyTrackerUiState(
            allTransactions = transactions,
            filteredTransactions = filtered,
            selectedFilter = filter,
            summary = summary,
            chartPoints = chartPoints,
            hasChartActivity = chartPoints.any { it.income > 0 || it.expense > 0 }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MoneyTrackerUiState(
            chartPoints = DateUtils.lastSevenDaysIso().map { (iso, shortDay, displayDate) ->
                DayChartPoint(
                    dateIso = iso,
                    shortDayLabel = if (iso == DateUtils.todayIso()) "Today" else shortDay,
                    displayDate = displayDate,
                    income = 0.0,
                    expense = 0.0,
                    isToday = iso == DateUtils.todayIso()
                )
            }
        )
    )

    fun setFilter(filter: DateFilter) {
        selectedFilter.value = filter
    }

    fun addTransaction(
        type: TransactionType,
        amount: Double,
        category: TransactionCategory,
        note: String,
        dateIso: String,
        source: String = "MANUAL",
        mpesaRef: String? = null
    ) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    type = type.name,
                    amount = amount,
                    category = category.name,
                    note = note.trim(),
                    dateIso = dateIso,
                    source = source,
                    mpesaRef = mpesaRef
                )
            )
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        lastDeleted = transaction
        viewModelScope.launch {
            repository.deleteTransaction(transaction.id)
        }
    }

    fun undoLastDelete() {
        val toRestore = lastDeleted ?: return
        lastDeleted = null
        viewModelScope.launch {
            repository.addTransaction(toRestore.copy(id = 0L))
        }
    }

    fun buildReportText(): String {
        val current = uiState.value
        return ReportExporter.buildTxtReport(
            transactions = current.allTransactions,
            summary = current.summary
        )
    }

    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
