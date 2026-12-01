package com.example.proyectobank.domain.usecase

import com.example.proyectobank.data.datasource.FirebaseTransactionRepositoryImpl
import com.example.proyectobank.domain.model.Transaction
import com.example.proyectobank.domain.repository.TransactionRepository

class GetTransactionsUseCase {
    private val transactionRepository: TransactionRepository = FirebaseTransactionRepositoryImpl()

    fun execute(
        accountNumber: String,
        onSuccess: (List<Transaction>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        transactionRepository.getTransactions(
            accountNumber = accountNumber,
            onSuccess = onSuccess,
            onFailure = onFailure
        )
    }
}
