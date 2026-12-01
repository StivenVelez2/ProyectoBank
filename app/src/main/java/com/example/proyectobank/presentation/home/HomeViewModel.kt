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
    private var loadedDocumentNumber = ""

    val account = mutableStateOf(Account())
    val transactions = mutableStateOf<List<Transaction>>(emptyList())
    val isLoading = mutableStateOf(false)
    val error = mutableStateOf<HomeError?>(null)

    fun loadData(documentNumber: String) {
        if (documentNumber == loadedDocumentNumber) {
            return
        }
        loadedDocumentNumber = documentNumber
        isLoading.value = true
        error.value = null

        getBalanceUseCase.execute(
            documentNumber = documentNumber,
            onSuccess = { accountResult ->
                if (accountResult != null) {
                    account.value = accountResult
                    loadTransactions(accountResult.accountNumber)
                } else {
                    isLoading.value = false
                    error.value = HomeError.ACCOUNT_NOT_FOUND
                }
            },
            onFailure = {
                isLoading.value = false
                error.value = HomeError.CONNECTION_ERROR
            }
        )
    }

    private fun loadTransactions(accountNumber: String) {
        getTransactionsUseCase.execute(
            accountNumber = accountNumber,
            onSuccess = { transactionsResult ->
                isLoading.value = false
                transactions.value = transactionsResult
            },
            onFailure = {
                isLoading.value = false
                error.value = HomeError.CONNECTION_ERROR
            }
        )
    }
}
