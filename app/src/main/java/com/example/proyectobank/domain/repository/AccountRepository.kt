package com.example.proyectobank.domain.repository

import com.example.proyectobank.domain.model.Account

interface AccountRepository {
    fun addAccount(account: Account, onSuccess: () -> Unit, onFailure: (Exception) -> Unit)
}
