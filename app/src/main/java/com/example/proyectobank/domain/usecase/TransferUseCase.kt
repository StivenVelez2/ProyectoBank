package com.example.proyectobank.domain.usecase

import com.example.proyectobank.data.datasource.FirebaseAccountRepositoryImpl
import com.example.proyectobank.domain.model.TransferResult
import com.example.proyectobank.domain.repository.AccountRepository

class TransferUseCase {
    private val accountRepository: AccountRepository = FirebaseAccountRepositoryImpl()

    fun execute(
        originDocumentNumber: String,
        destinationDocumentNumber: String,
        amount: Double,
        onResult: (TransferResult) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        accountRepository.transfer(
            originDocumentNumber = originDocumentNumber,
            destinationDocumentNumber = destinationDocumentNumber,
            amount = amount,
            onResult = onResult,
            onFailure = onFailure
        )
    }
}
