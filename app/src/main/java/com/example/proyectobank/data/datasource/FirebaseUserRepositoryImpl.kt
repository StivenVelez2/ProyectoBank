package com.example.proyectobank.data.datasource

import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.repository.UserRepository
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class FirebaseUserRepositoryImpl : UserRepository {

    override fun getUser(
        documentNumber: String,
        onSuccess: (User?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val usersCollection = db.collection("users")
        usersCollection.document(documentNumber).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val user = User(
                        documentNumber = document.id,
                        password = document.getString("password") ?: "",
                        firstName = document.getString("firstName") ?: "",
                        lastName = document.getString("lastName") ?: "",
                        email = document.getString("email") ?: "",
                        phoneNumber = document.getString("phoneNumber") ?: ""
                    )
                    onSuccess(user)
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }

    override fun addUser(
        user: User,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val usersCollection = db.collection("users")
        val data = hashMapOf(
            "documentNumber" to user.documentNumber,
            "firstName" to user.firstName,
            "lastName" to user.lastName,
            "email" to user.email,
            "phoneNumber" to user.phoneNumber,
            "password" to user.password
        )
        usersCollection.document(user.documentNumber).set(data)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }

    override fun updateUser(
        user: User,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val usersCollection = db.collection("users")
        val data = hashMapOf(
            "documentNumber" to user.documentNumber,
            "firstName" to user.firstName,
            "lastName" to user.lastName,
            "email" to user.email,
            "phoneNumber" to user.phoneNumber,
            "password" to user.password
        )
        usersCollection.document(user.documentNumber).set(data)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
}
