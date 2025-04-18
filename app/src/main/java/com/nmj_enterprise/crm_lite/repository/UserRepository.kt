package com.nmj_enterprise.crm_lite.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nmj_enterprise.crm_lite.model.User

class UserRepository {
    // Referentie naar de Firestore database instance
    private val fbDatabase = Firebase.firestore

    // Haal de lijst van gebruikers op uit de database
    fun getUserListByAdminId(adminId: String, callback: (Result<List<User>>) -> Unit) {
        fbDatabase.collection("user")
            .whereEqualTo("adminId", adminId)
            .get()
            .addOnSuccessListener { result ->
                // Maakt een lijst aan en vult deze met de gebruikers
                val userList = result.map { it.toObject(User::class.java) }
                callback(Result.success(userList))
            }
            .addOnFailureListener { exception ->
                // Geeft een foutmelding weer
                callback(Result.failure(exception))
            }
    }

    // Voeg een nieuwe gebruiker toe aan de database
    fun addUser(newUser: User, callback: (Result<User>) -> Unit) {
        // Haal de collectie op uit de database
        fbDatabase.collection("user")
            .document(newUser.id)
            // Voeg een nieuwe gebruiker toe aan de database
            .set(newUser)
            // Als het toevoegen van de gebruiker is gelukt
            .addOnSuccessListener {
                // Geeft de nieuwe gebruiker terug, met de ID van de toegevoegde gebruiker
                callback(Result.success(newUser))
            }
            // Als het toevoegen van de gebruiker is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    // Update een gebruiker in de database
    fun updateUser(user: User, callback: (Result<Boolean>) -> Unit) {
        // Haal de huidige gebruiker op
        val currentUser = FirebaseAuth.getInstance().currentUser

        // Als de huidige gebruiker niet null is
        if (currentUser != null) {
            // Verander het e-mailadres van de huidige gebruiker
            currentUser.verifyBeforeUpdateEmail(user.email)
                // Als het veranderen van het e-mailadres is gelukt
                .addOnSuccessListener {
                    // Update het wachtwoord van de huidige gebruiker als het niet leeg is
                    if (user.password.isNotEmpty()) {
                        currentUser.updatePassword(user.password)
                            // Als het veranderen van het wachtwoord is gelukt
                            .addOnSuccessListener {
                                // Sla de rest van de gegevens op in de database
                                fbDatabase.collection("user").document(user.id)
                                    .set(user)
                                    .addOnSuccessListener {
                                        callback(Result.success(true))
                                    }
                                    .addOnFailureListener { exception ->
                                        callback(Result.failure(exception))
                                    }
                            }
                            .addOnFailureListener { exception ->
                                callback(Result.failure(exception))
                            }
                        // Als het wachtwoord leeg is, sla dan alleen de rest van de gegevens op
                    } else {
                        // Sla de rest van de gegevens op in de database
                        fbDatabase.collection("user").document(user.id)
                            .set(user)
                            .addOnSuccessListener {
                                callback(Result.success(true))
                            }
                            .addOnFailureListener { exception ->
                                callback(Result.failure(exception))
                            }
                    }
                }
                .addOnFailureListener { exception ->
                    callback(Result.failure(exception))
                }
        } else {
            callback(Result.failure(Exception("No authenticated user found")))
        }
    }

    fun deleteUser(userId: String, callback: (Result<Boolean>) -> Unit) {
        // Verwijder een gebruiker uit de database
        fbDatabase.collection("user").document(userId)
            .delete()
            // Als het verwijderen van de gebruiker is gelukt
            .addOnSuccessListener {
                // Geeft true terug
                callback(Result.success(true))
            }
            // Als het verwijderen van de gebruiker is mislukt
            .addOnFailureListener { exception ->
                // Geeft een errormelding terug
                callback(Result.failure(exception))
            }
    }

    // Haal een gebruiker op uit de database op basis van de ID
    fun getUserById(userId: String, callback: (Result<User>) -> Unit) {
        // Roep de juiste collectie op uit de database
        fbDatabase.collection("user")
            // Zoek naar de gebruiker met de opgegeven ID
            .document(userId)
            // Haal de gegevens op
            .get()
            // Als het ophalen van de gebruiker is gelukt
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Maak een User object aan met de gegevens van de gebruiker
                    val user = document.toObject(User::class.java)
                    // Controleer of de gebruiker niet null is
                    if (user != null) {
                        user.id = document.id // Set the document ID to the `id` field
                        callback(Result.success(user))
                    } else {
                        // Als de gebruiker null is, geef een foutmelding terug
                        callback(Result.failure(Exception("Gebruiker data niet gevonden")))
                    }
                } else {
                    callback(Result.failure(Exception("Gebruiker niet gevonden")))
                }
            }
            .addOnFailureListener { exception ->
                callback(Result.failure(exception))
            }
    }

    // Haal een gebruiker op uit de database op basis van het e-mailadres
    fun getUserByEmail(email: String, callback: (Result<User>) -> Unit) {
        // Roep de juiste collectie op uit de database
        fbDatabase.collection("user")
            // Zoek naar de gebruiker met het opgegeven e-mailadres
            .whereEqualTo("email", email)
            // Haal de gegevens op
            .get()
            // Als het ophalen van de gebruiker is gelukt
            .addOnSuccessListener { result ->
                // Controleer of er een gebruiker is gevonden
                if (result.isEmpty) {
                    // Als er geen gebruiker is gevonden, geef een foutmelding terug
                    callback(Result.failure(Exception("Gebruiker niet gevonden")))
                } else {
                    // Zet de eerste (en hopelijk enige) gebruiker om naar een User object
                    val user = result.documents[0].toObject(User::class.java)
                    // Controleer of de gebruiker niet null is
                    if (user != null) {
                        // Geef de gebruiker terug
                        callback(Result.success(user))
                    } else {
                        // Als de gebruiker null is, geef een foutmelding terug
                        callback(Result.failure(Exception("Gebruiker niet gevonden")))
                    }
                }
            }
            // Als het ophalen van de gebruiker is mislukt
            .addOnFailureListener { exception ->
                // Geef een foutmelding terug
                callback(Result.failure(exception))
            }
    }
}