package com.example.proyectobank.domain.usecase

import com.example.proyectobank.data.datasource.FirebaseUserRepositoryImpl
import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.repository.UserRepository

class UpdateUserUseCase {
    private val userRepository: UserRepository = FirebaseUserRepositoryImpl()

    fun execute(
        user: User,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userRepository.updateUser(
            user = user,
            onSuccess = onSuccess,
            onFailure = onFailure
        )
    }
}
