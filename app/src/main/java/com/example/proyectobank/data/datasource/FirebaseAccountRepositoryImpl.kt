package com.example.proyectobank.data.datasource

import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.model.TransferResult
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

    override fun transfer(
        originDocumentNumber: String,
        destinationDocumentNumber: String,
        amount: Double,
        onResult: (TransferResult) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val accountsCollection = db.collection("accounts")
        val originRef = accountsCollection.document(originDocumentNumber)
        val destinationRef = accountsCollection.document(destinationDocumentNumber)
        val transactionRef = db.collection("transactions").document()

        db.runTransaction { transaction ->
            val originSnapshot = transaction.get(originRef)
            val destinationSnapshot = transaction.get(destinationRef)

            if (!originSnapshot.exists()) {
                TransferResult.ORIGIN_ACCOUNT_NOT_FOUND
            } else if (!destinationSnapshot.exists()) {
                TransferResult.DESTINATION_ACCOUNT_NOT_FOUND
            } else {
                val originBalance = originSnapshot.getDouble("balance") ?: 0.0
                if (originBalance < amount) {
                    TransferResult.INSUFFICIENT_FUNDS
                } else {
                    val destinationBalance = destinationSnapshot.getDouble("balance") ?: 0.0
                    transaction.update(originRef, "balance", originBalance - amount)
                    transaction.update(destinationRef, "balance", destinationBalance + amount)
                    transaction.set(
                        transactionRef,
                        hashMapOf(
                            "id" to transactionRef.id,
                            "originAccountNumber" to
                                (originSnapshot.getString("accountNumber") ?: originSnapshot.id),
                            "destinationAccountNumber" to
                                (destinationSnapshot.getString("accountNumber") ?: destinationSnapshot.id),
                            "amount" to amount,
                            "timestamp" to System.currentTimeMillis()
                        )
                    )
                    TransferResult.SUCCESS
                }
            }
        }.addOnSuccessListener { result ->
            onResult(result)
        }.addOnFailureListener { exception ->
            onFailure(exception)
        }
    }
}
