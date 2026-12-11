package com.example.data

import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val transactionDao: TransactionDao) {
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    suspend fun insert(transaction: TransactionEntity) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun update(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun delete(id: Long) {
        transactionDao.deleteTransaction(id)
    }

    suspend fun updateSettledStatus(id: Long, isSettled: Boolean) {
        transactionDao.updateSettledStatus(id, isSettled)
    }

    suspend fun deleteAll() {
        transactionDao.deleteAll()
    }
}
