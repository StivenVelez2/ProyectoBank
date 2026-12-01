package com.example.proyectobank.domain.usecase

import com.example.proyectobank.data.datasource.FirebaseUserRepositoryImpl
import com.example.proyectobank.data.security.PasswordHasher
import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.repository.UserRepository

class LoginUseCase {
    private val userRepository: UserRepository = FirebaseUserRepositoryImpl()

    fun execute(
        documentNumber: String,
        password: String,
        onResult: (User?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userRepository.getUser(
            documentNumber = documentNumber,
            onSuccess = { user ->
                if (user != null && user.passwordHash == PasswordHasher.hash(password)) {
                    onResult(user)
                } else {
                    onResult(null)
                }
            },
            onFailure = onFailure
        )
    }
}
