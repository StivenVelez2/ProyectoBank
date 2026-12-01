package com.example.proyectobank.data.datasource

import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.repository.AccountRepository
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class FirebaseAccountRepositoryImpl : AccountRepository {

    private val db = Firebase.firestore
    private val accountsCollection = db.collection("accounts")

    override fun addAccount(
        account: Account,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val data = hashMapOf(
            "accountNumber" to account.accountNumber,
            "ownerDocumentNumber" to account.ownerDocumentNumber,
            "balance" to account.balance
        )
        accountsCollection.document(account.accountNumber).set(data)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
}
