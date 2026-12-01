package com.example.proyectobank.presentation.login

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.usecase.LoginUseCase

class LoginViewModel : ViewModel() {
    private val loginUseCase = LoginUseCase()

    val documentNumber = mutableStateOf("")
    val password = mutableStateOf("")
    val error = mutableStateOf<LoginError?>(null)
    val isLoading = mutableStateOf(false)

    fun changeDocumentNumber(newDocumentNumber: String) {
        documentNumber.value = newDocumentNumber
        error.value = null
    }

    fun changePassword(newPassword: String) {
        password.value = newPassword
        error.value = null
    }

    fun login(onLoginSuccess: (User) -> Unit) {
        val document = documentNumber.value.trim()
        val pass = password.value

        if (document.isEmpty() || pass.isEmpty()) {
            error.value = LoginError.EMPTY_FIELDS
            return
        }
        if (document.toLongOrNull() == null) {
            error.value = LoginError.INVALID_DOCUMENT
            return
        }

        isLoading.value = true
        error.value = null

        loginUseCase.execute(
            documentNumber = document,
            password = pass,
            onResult = { user ->
                isLoading.value = false
                if (user != null) {
                    password.value = ""
                    onLoginSuccess(user)
                } else {
                    error.value = LoginError.INVALID_CREDENTIALS
                }
            },
            onFailure = {
                isLoading.value = false
                error.value = LoginError.CONNECTION_ERROR
            }
        )
    }
}
