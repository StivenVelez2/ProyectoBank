package com.example.proyectobank.presentation.transfer

enum class TransferError {
    EMPTY_FIELDS,
    INVALID_DOCUMENT,
    SAME_ACCOUNT,
    INVALID_AMOUNT,
    DESTINATION_NOT_FOUND,
    INSUFFICIENT_FUNDS,
    CONNECTION_ERROR
}
