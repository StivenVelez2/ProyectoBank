package com.example.proyectobank.data.datasource

import com.example.proyectobank.data.security.PasswordHasher
import com.example.proyectobank.domain.model.User
import com.example.proyectobank.domain.repository.UserRepository
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.firestore

class FirebaseUserRepositoryImpl : UserRepository {

    override fun getUser(
        documentNumber: String,
        onSuccess: (User?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val db = Firebase.firestore
        val usersCollection = db.collection("users")
        usersCollection
            .whereEqualTo("documentNumber", documentNumber)
            .limit(1)
            .get()
            .addOnSuccessListener { snapshot ->
                val document = snapshot.documents.firstOrNull()
                if (document != null) {
                    onSuccess(document.toUser())
                    return@addOnSuccessListener
                }

                // Compatibilidad con usuarios creados por la versión anterior,
                // que usaba el número de documento como ID del documento.
                usersCollection.document(documentNumber).get()
                    .addOnSuccessListener { legacyDocument ->
                        onSuccess(if (legacyDocument.exists()) legacyDocument.toUser() else null)
                    }
                    .addOnFailureListener { exception ->
                        onFailure(exception)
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
            "passwordHash" to PasswordHasher.hash(user.password)
        )
        usersCollection.document().set(data)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }

    private fun DocumentSnapshot.toUser(): User = User(
        uid = id,
        documentNumber = getString("documentNumber") ?: id,
        password = getString("password") ?: "",
        passwordHash = getString("passwordHash") ?: "",
        firstName = getString("firstName") ?: "",
        lastName = getString("lastName") ?: "",
        email = getString("email") ?: "",
        phoneNumber = getString("phoneNumber") ?: ""
    )
}
