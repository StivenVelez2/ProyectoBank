package com.example.proyectobank.domain.usecase

import com.example.proyectobank.data.datasource.FirebaseAccountRepositoryImpl
import com.example.proyectobank.data.datasource.FirebaseTransactionRepositoryImpl
import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.model.Transaction
import com.example.proyectobank.domain.model.TransferResult
import com.example.proyectobank.domain.repository.AccountRepository
import com.example.proyectobank.domain.repository.TransactionRepository

class TransferUseCase {
    private val accountRepository: AccountRepository = FirebaseAccountRepositoryImpl()
    private val transactionRepository: TransactionRepository = FirebaseTransactionRepositoryImpl()

    fun execute(
        originDocumentNumber: String,
        destinationDocumentNumber: String,
        amount: Double,
        onResult: (TransferResult) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        accountRepository.getAccount(
            documentNumber = originDocumentNumber,
            onSuccess = { originAccount ->
                if (originAccount == null) {
                    onResult(TransferResult.ORIGIN_ACCOUNT_NOT_FOUND)
                } else if (originAccount.balance < amount) {
                    onResult(TransferResult.INSUFFICIENT_FUNDS)
                } else {
                    findDestination(originAccount, destinationDocumentNumber, amount, onResult, onFailure)
                }
            },
            onFailure = onFailure
        )
    }

    private fun findDestination(
        originAccount: Account,
        destinationDocumentNumber: String,
        amount: Double,
        onResult: (TransferResult) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        accountRepository.getAccount(
            documentNumber = destinationDocumentNumber,
            onSuccess = { destinationAccount ->
                if (destinationAccount == null) {
                    onResult(TransferResult.DESTINATION_ACCOUNT_NOT_FOUND)
                } else {
                    moveMoney(originAccount, destinationAccount, amount, onResult, onFailure)
                }
            },
            onFailure = onFailure
        )
    }

    private fun moveMoney(
        originAccount: Account,
        destinationAccount: Account,
        amount: Double,
        onResult: (TransferResult) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        accountRepository.updateBalance(
            accountNumber = originAccount.accountNumber,
            newBalance = originAccount.balance - amount,
            onSuccess = {
                accountRepository.updateBalance(
                    accountNumber = destinationAccount.accountNumber,
                    newBalance = destinationAccount.balance + amount,
                    onSuccess = {
                        val transaction = Transaction(
                            originAccountNumber = originAccount.accountNumber,
                            destinationAccountNumber = destinationAccount.accountNumber,
                            amount = amount,
                            timestamp = System.currentTimeMillis()
                        )
                        transactionRepository.addTransaction(
                            transaction = transaction,
                            onSuccess = { onResult(TransferResult.SUCCESS) },
                            onFailure = onFailure
                        )
                    },
                    onFailure = onFailure
                )
            },
            onFailure = onFailure
        )
    }
}
