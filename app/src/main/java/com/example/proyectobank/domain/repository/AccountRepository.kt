package com.example.proyectobank.domain.repository

import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.model.TransferResult

interface AccountRepository {
    fun addAccount(account: Account, onSuccess: () -> Unit, onFailure: (Exception) -> Unit)
    fun getAccount(documentNumber: String, onSuccess: (Account?) -> Unit, onFailure: (Exception) -> Unit)
    fun transfer(
        originDocumentNumber: String,
        destinationDocumentNumber: String,
        amount: Double,
        onResult: (TransferResult) -> Unit,
        onFailure: (Exception) -> Unit
    )
}
