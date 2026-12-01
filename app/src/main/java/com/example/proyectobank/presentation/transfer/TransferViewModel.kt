package com.example.proyectobank.presentation.transfer

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.proyectobank.domain.model.TransferResult
import com.example.proyectobank.domain.usecase.TransferUseCase

class TransferViewModel : ViewModel() {
    private val transferUseCase = TransferUseCase()

    val destinationDocument = mutableStateOf("")
    val amount = mutableStateOf("")
    val error = mutableStateOf<TransferError?>(null)
    val isLoading = mutableStateOf(false)

    fun changeDestinationDocument(newDestinationDocument: String) {
        destinationDocument.value = newDestinationDocument
        error.value = null
    }

    fun changeAmount(newAmount: String) {
        amount.value = newAmount
        error.value = null
    }

    fun transfer(originDocumentNumber: String, onTransferSuccess: () -> Unit) {
        val destination = destinationDocument.value.trim()
        val amountText = amount.value.trim().replace(',', '.')

        if (destination.isEmpty() || amountText.isEmpty()) {
            error.value = TransferError.EMPTY_FIELDS
            return
        }
        if (destination.toLongOrNull() == null) {
            error.value = TransferError.INVALID_DOCUMENT
            return
        }
        if (destination == originDocumentNumber) {
            error.value = TransferError.SAME_ACCOUNT
            return
        }

        val amountValue = amountText.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0.0) {
            error.value = TransferError.INVALID_AMOUNT
            return
        }

        isLoading.value = true
        error.value = null

        transferUseCase.execute(
            originDocumentNumber = originDocumentNumber,
            destinationDocumentNumber = destination,
            amount = amountValue,
            onResult = { result ->
                isLoading.value = false
                when (result) {
                    TransferResult.SUCCESS -> onTransferSuccess()
                    TransferResult.DESTINATION_ACCOUNT_NOT_FOUND ->
                        error.value = TransferError.DESTINATION_NOT_FOUND
                    TransferResult.INSUFFICIENT_FUNDS ->
                        error.value = TransferError.INSUFFICIENT_FUNDS
                    TransferResult.ORIGIN_ACCOUNT_NOT_FOUND ->
                        error.value = TransferError.CONNECTION_ERROR
                }
            },
            onFailure = {
                isLoading.value = false
                error.value = TransferError.CONNECTION_ERROR
            }
        )
    }
}
