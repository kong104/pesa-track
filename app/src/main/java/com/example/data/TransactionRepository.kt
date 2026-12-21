package com.example.data

import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val dao: TransactionDao) {
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()

    suspend fun addTransaction(transaction: TransactionEntity): Long =
        dao.insertTransaction(transaction)

    suspend fun deleteTransaction(id: Long) =
        dao.deleteTransactionById(id)
}
