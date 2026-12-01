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

    override fun getAccount(
        documentNumber: String,
        onSuccess: (Account?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val accountsCollection = db.collection("accounts")
        accountsCollection.document(documentNumber).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val account = Account(
                        accountNumber = document.getString("accountNumber") ?: document.id,
                        ownerDocumentNumber = document.getString("ownerDocumentNumber") ?: "",
                        balance = document.getDouble("balance") ?: 0.0
                    )
                    onSuccess(account)
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }

    override fun updateBalance(
        accountNumber: String,
        newBalance: Double,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val accountsCollection = db.collection("accounts")
        val data = hashMapOf(
            "accountNumber" to accountNumber,
            "ownerDocumentNumber" to accountNumber,
            "balance" to newBalance
        )
        accountsCollection.document(accountNumber).set(data)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
}
