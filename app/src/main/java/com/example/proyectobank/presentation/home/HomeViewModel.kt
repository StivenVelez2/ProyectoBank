package com.example.proyectobank.presentation.home

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.model.Transaction
import com.example.proyectobank.domain.usecase.GetBalanceUseCase
import com.example.proyectobank.domain.usecase.GetTransactionsUseCase

class HomeViewModel : ViewModel() {
    private val getBalanceUseCase = GetBalanceUseCase()
    private val getTransactionsUseCase = GetTransactionsUseCase()

    val account = mutableStateOf(Account())
    val transactions = mutableStateOf<List<Transaction>>(emptyList())
    val isLoading = mutableStateOf(false)
    val hasError = mutableStateOf(false)

    fun loadData(documentNumber: String) {
        if (documentNumber.isEmpty()) {
            hasError.value = true
            return
        }

        isLoading.value = true
        hasError.value = false
        account.value = Account()
        transactions.value = emptyList()

        getBalanceUseCase.execute(
            documentNumber = documentNumber,
            onSuccess = { accountResult ->
                if (accountResult == null) {
                    isLoading.value = false
                    hasError.value = true
                } else {
                    account.value = accountResult
                    loadTransactions(accountResult.accountNumber)
                }
            },
            onFailure = {
                isLoading.value = false
                hasError.value = true
            }
        )
    }

    private fun loadTransactions(accountNumber: String) {
        getTransactionsUseCase.execute(
            accountNumber = accountNumber,
            onSuccess = { transactionsResult ->
                transactions.value = transactionsResult.sortedByDescending { it.timestamp }
                isLoading.value = false
            },
            onFailure = {
                isLoading.value = false
                hasError.value = true
            }
        )
    }
}
