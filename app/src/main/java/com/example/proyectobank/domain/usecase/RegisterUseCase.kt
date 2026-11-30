package com.example.proyectobank.domain.usecase

import com.example.proyectobank.data.datasource.FirebaseAccountRepositoryImpl
import com.example.proyectobank.data.datasource.FirebaseUserRepositoryImpl
import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.repository.AccountRepository
import com.example.proyectobank.domain.repository.UserRepository

class RegisterUseCase {
    private val userRepository: UserRepository = FirebaseUserRepositoryImpl()
    private val accountRepository: AccountRepository = FirebaseAccountRepositoryImpl()
    private val initialBalance = 100000.0

    fun execute(
        user: User,
        onSuccess: () -> Unit,
        onUserExists: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userRepository.getUser(
            documentNumber = user.documentNumber,
            onSuccess = { existingUser ->
                if (existingUser != null) {
                    onUserExists()
                } else {
                    userRepository.addUser(
                        user = user,
                        onSuccess = {
                            val account = Account(
                                accountNumber = user.documentNumber,
                                ownerDocumentNumber = user.documentNumber,
                                balance = initialBalance
                            )
                            accountRepository.addAccount(
                                account = account,
                                onSuccess = onSuccess,
                                onFailure = onFailure
                            )
                        },
                        onFailure = onFailure
                    )
                }
            },
            onFailure = onFailure
        )
    }
}
