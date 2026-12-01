package com.example.proyectobank.data.datasource

import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.repository.AccountRepository
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class FirebaseAccountRepositoryImpl : AccountRepository {

    override fun addAccount(
        account: Account,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val accountsCollection = db.collection("accounts")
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
