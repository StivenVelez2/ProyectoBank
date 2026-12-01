package com.example.proyectobank.presentation.profile

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.usecase.GetUserUseCase
import com.example.proyectobank.domain.usecase.UpdateUserUseCase

class ProfileViewModel : ViewModel() {
    private val getUserUseCase = GetUserUseCase()
    private val updateUserUseCase = UpdateUserUseCase()
    private var loadedDocumentNumber = ""
    private var currentUser = User()

    val documentNumber = mutableStateOf("")
    val firstName = mutableStateOf("")
    val lastName = mutableStateOf("")
    val email = mutableStateOf("")
    val phoneNumber = mutableStateOf("")
    val error = mutableStateOf<ProfileError?>(null)
    val isLoading = mutableStateOf(false)
    val isSaved = mutableStateOf(false)

    fun loadUser(newDocumentNumber: String) {
        if (newDocumentNumber == loadedDocumentNumber) {
            return
        }
        loadedDocumentNumber = newDocumentNumber
        isLoading.value = true
        error.value = null

        getUserUseCase.execute(
            documentNumber = newDocumentNumber,
            onSuccess = { user ->
                isLoading.value = false
                if (user != null) {
                    currentUser = user
                    documentNumber.value = user.documentNumber
                    firstName.value = user.firstName
                    lastName.value = user.lastName
                    email.value = user.email
                    phoneNumber.value = user.phoneNumber
                } else {
                    error.value = ProfileError.USER_NOT_FOUND
                }
            },
            onFailure = {
                isLoading.value = false
                error.value = ProfileError.CONNECTION_ERROR
            }
        )
    }

    fun changeFirstName(newFirstName: String) {
        firstName.value = newFirstName
        error.value = null
        isSaved.value = false
    }

    fun changeLastName(newLastName: String) {
        lastName.value = newLastName
        error.value = null
        isSaved.value = false
    }

    fun changeEmail(newEmail: String) {
        email.value = newEmail
        error.value = null
        isSaved.value = false
    }

    fun changePhoneNumber(newPhoneNumber: String) {
        phoneNumber.value = newPhoneNumber
        error.value = null
        isSaved.value = false
    }

    fun saveChanges() {
        val name = firstName.value.trim()
        val surname = lastName.value.trim()
        val userEmail = email.value.trim()
        val phone = phoneNumber.value.trim()

        if (name.isEmpty() || surname.isEmpty() || userEmail.isEmpty() || phone.isEmpty()) {
            error.value = ProfileError.EMPTY_FIELDS
            return
        }
        if (phone.toLongOrNull() == null) {
            error.value = ProfileError.INVALID_PHONE
            return
        }

        isLoading.value = true
        error.value = null
        isSaved.value = false

        val updatedUser = User(
            documentNumber = currentUser.documentNumber,
            passwordHash = currentUser.passwordHash,
            firstName = name,
            lastName = surname,
            email = userEmail,
            phoneNumber = phone
        )

        updateUserUseCase.execute(
            user = updatedUser,
            onSuccess = {
                isLoading.value = false
                currentUser = updatedUser
                isSaved.value = true
            },
            onFailure = {
                isLoading.value = false
                error.value = ProfileError.CONNECTION_ERROR
            }
        )
    }
}
