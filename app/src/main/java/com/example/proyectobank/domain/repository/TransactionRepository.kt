package com.example.proyectobank.domain.repository

import com.example.proyectobank.domain.model.Transaction

interface TransactionRepository {
    fun getTransactions(accountNumber: String, onSuccess: (List<Transaction>) -> Unit, onFailure: (Exception) -> Unit)
    fun addTransaction(transaction: Transaction, onSuccess: () -> Unit, onFailure: (Exception) -> Unit)
}
