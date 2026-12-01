package com.example.proyectobank.domain.usecase

import com.example.proyectobank.data.datasource.FirebaseUserRepositoryImpl
import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.repository.UserRepository

class GetUserUseCase {
    private val userRepository: UserRepository = FirebaseUserRepositoryImpl()

    fun execute(
        documentNumber: String,
        onSuccess: (User?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userRepository.getUser(
            documentNumber = documentNumber,
            onSuccess = onSuccess,
            onFailure = onFailure
        )
    }
}
