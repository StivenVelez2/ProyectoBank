package com.example.proyectobank.domain.usecase

import com.example.proyectobank.data.datasource.FirebaseAccountRepositoryImpl
import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.repository.AccountRepository

class GetBalanceUseCase {
    private val accountRepository: AccountRepository = FirebaseAccountRepositoryImpl()

    fun execute(
        documentNumber: String,
        onSuccess: (Account?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        accountRepository.getAccount(
            documentNumber = documentNumber,
            onSuccess = onSuccess,
            onFailure = onFailure
        )
    }
}
