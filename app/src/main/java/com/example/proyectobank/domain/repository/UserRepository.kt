package com.example.proyectobank.domain.repository

import com.example.proyectobank.domain.model.User

interface UserRepository {
    fun getUser(documentNumber: String, onSuccess: (User?) -> Unit, onFailure: (Exception) -> Unit)
    fun addUser(user: User, onSuccess: () -> Unit, onFailure: (Exception) -> Unit)
    fun updateUser(user: User, onSuccess: () -> Unit, onFailure: (Exception) -> Unit)
}
