package com.example.proyectobank.presentation.register

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.usecase.RegisterUseCase

class RegisterViewModel : ViewModel() {
    private val registerUseCase = RegisterUseCase()

    val documentNumber = mutableStateOf("")
    val firstName = mutableStateOf("")
    val lastName = mutableStateOf("")
    val email = mutableStateOf("")
    val phoneNumber = mutableStateOf("")
    val password = mutableStateOf("")
    val confirmPassword = mutableStateOf("")
    val error = mutableStateOf<RegisterError?>(null)
    val isLoading = mutableStateOf(false)

    fun changeDocumentNumber(newDocumentNumber: String) {
        documentNumber.value = newDocumentNumber
        error.value = null
    }

    fun changeFirstName(newFirstName: String) {
        firstName.value = newFirstName
        error.value = null
    }

    fun changeLastName(newLastName: String) {
        lastName.value = newLastName
        error.value = null
    }

    fun changeEmail(newEmail: String) {
        email.value = newEmail
        error.value = null
    }

    fun changePhoneNumber(newPhoneNumber: String) {
        phoneNumber.value = newPhoneNumber
        error.value = null
    }

    fun changePassword(newPassword: String) {
        password.value = newPassword
        error.value = null
    }

    fun changeConfirmPassword(newConfirmPassword: String) {
        confirmPassword.value = newConfirmPassword
        error.value = null
    }

    fun register(onRegisterSuccess: () -> Unit) {
        val document = documentNumber.value.trim()
        val name = firstName.value.trim()
        val surname = lastName.value.trim()
        val userEmail = email.value.trim()
        val phone = phoneNumber.value.trim()
        val pass = password.value
        val confirmPass = confirmPassword.value

        if (
            document.isEmpty() ||
            name.isEmpty() ||
            surname.isEmpty() ||
            userEmail.isEmpty() ||
            phone.isEmpty() ||
            pass.isEmpty() ||
            confirmPass.isEmpty()
        ) {
            error.value = RegisterError.EMPTY_FIELDS
            return
        }
        if (document.toLongOrNull() == null) {
            error.value = RegisterError.INVALID_DOCUMENT
            return
        }
        if (phone.toLongOrNull() == null) {
            error.value = RegisterError.INVALID_PHONE
            return
        }
        if (pass != confirmPass) {
            error.value = RegisterError.PASSWORDS_DO_NOT_MATCH
            return
        }

        isLoading.value = true
        error.value = null

        val user = User(
            documentNumber = document,
            password = pass,
            firstName = name,
            lastName = surname,
            email = userEmail,
            phoneNumber = phone
        )

        registerUseCase.execute(
            user = user,
            onSuccess = {
                isLoading.value = false
                onRegisterSuccess()
            },
            onUserExists = {
                isLoading.value = false
                error.value = RegisterError.USER_ALREADY_EXISTS
            },
            onFailure = {
                isLoading.value = false
                error.value = RegisterError.CONNECTION_ERROR
            }
        )
    }
}
