package com.example.proyectobank.domain.model

enum class TransferResult {
    SUCCESS,
    ORIGIN_ACCOUNT_NOT_FOUND,
    DESTINATION_ACCOUNT_NOT_FOUND,
    INSUFFICIENT_FUNDS
}
