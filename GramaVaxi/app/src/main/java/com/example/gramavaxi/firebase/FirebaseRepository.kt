package com.example.gramavaxi.firebase

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    fun getAnimals(
        onResult: (List<HashMap<String, String>>) -> Unit
    ) {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(userId)
            .collection("animals")
            .addSnapshotListener { result, error ->

                if (error != null || result == null) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }

                val animalList = mutableListOf<HashMap<String, String>>()

                for (document in result) {
                    val item = hashMapOf(
                        "name" to document.getString("name").orEmpty(),
                        "type" to document.getString("type").orEmpty(),
                        "breed" to document.getString("breed").orEmpty(),
                        "age" to document.getString("age").orEmpty(),
                        "weight" to document.getString("weight").orEmpty(),
                        "lastDate" to document.getString("lastDate").orEmpty(),
                        "nextDate" to document.getString("nextDate").orEmpty(),
                        "imageUrl" to document.getString("imageUrl").orEmpty()
                    )

                    animalList.add(item)
                }

                onResult(animalList)
            }
    }

    fun saveAnimal(
        name: String,
        type: String,
        breed: String,
        age: String,
        weight: String,
        lastDate: String,
        nextDate: String,
        photoUri: Uri?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            onError("User not logged in")
            return
        }

        val animalId = UUID.randomUUID().toString()

        val animal = hashMapOf(
            "name" to name,
            "type" to type,
            "breed" to breed,
            "age" to age,
            "weight" to weight,
            "lastDate" to lastDate,
            "nextDate" to nextDate,
            "imageUrl" to ""
        )

        db.collection("users")
            .document(userId)
            .collection("animals")
            .document(animalId)
            .set(animal)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { error ->
                onError(error.message ?: "Animal save failed")
            }
    }

}