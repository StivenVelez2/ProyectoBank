package com.example.proyectobank.data.datasource

import com.example.proyectobank.domain.model.Transaction
import com.example.proyectobank.domain.repository.TransactionRepository
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class FirebaseTransactionRepositoryImpl : TransactionRepository {

    override fun getTransactions(
        accountNumber: String,
        onSuccess: (List<Transaction>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val transactionsCollection = db.collection("transactions")
        transactionsCollection.get()
            .addOnSuccessListener { snapshot ->
                val transactions = mutableListOf<Transaction>()
                for (document in snapshot.documents) {
                    val origin = document.getString("originAccountNumber") ?: ""
                    val destination = document.getString("destinationAccountNumber") ?: ""
                    if (origin == accountNumber || destination == accountNumber) {
                        transactions.add(
                            Transaction(
                                id = document.id,
                                originAccountNumber = origin,
                                destinationAccountNumber = destination,
                                amount = document.getDouble("amount") ?: 0.0,
                                timestamp = document.getLong("timestamp") ?: 0L
                            )
                        )
                    }
                }
                onSuccess(transactions)
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }

    override fun addTransaction(
        transaction: Transaction,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val transactionsCollection = db.collection("transactions")
        val data = hashMapOf(
            "originAccountNumber" to transaction.originAccountNumber,
            "destinationAccountNumber" to transaction.destinationAccountNumber,
            "amount" to transaction.amount,
            "timestamp" to transaction.timestamp
        )
        transactionsCollection.document().set(data)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
}
