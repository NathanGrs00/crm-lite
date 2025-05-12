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
        // Roep de juiste collectie op uit de database
        fbDatabase.collection("user")
            // Filter de gebruikers op basis van de adminId
            .whereEqualTo("adminId", adminId)
            // Haal de gegevens op
            .get()
            // Als het ophalen van de gegevens is gelukt
            .addOnSuccessListener { result ->
                // Maakt een lijst aan en vult deze met de gebruikers
                val userList = result.map { document ->
                    // Zet de gegevens om naar een User object
                    document.toObject(User::class.java)
                }
                // Geeft de lijst van gebruikers terug
                callback(Result.success(userList))
            }
            // Als het ophalen van de gegevens is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding weer
                callback(Result.failure(exception))
            }
    }

    // Voeg een nieuwe gebruiker toe aan de database
    fun addUser(newUser: User, callback: (Result<User>) -> Unit) {
        // Haal de collectie op uit de database
        fbDatabase.collection("user")
            // Specificeer de document ID van de nieuwe gebruiker
            .document(newUser.id)
            // Vervang de gegevens van de gebruiker in de database
            // Er wordt set gebruikt, omdat we de Firebase uid als document ID gebruiken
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

        // Als de huidige gebruiker null is, geef een foutmelding terug
        if (currentUser == null) {
            callback(Result.failure(Exception("No authenticated user found")))
            return
        }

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
                            saveUserData(user, callback)
                        }
                        // Als het veranderen van het wachtwoord is mislukt
                        .addOnFailureListener { exception ->
                            callback(Result.failure(exception))
                        }
                // Als het wachtwoord leeg is, sla dan alleen de rest van de gegevens op
                } else {
                    saveUserData(user, callback)
                }
            }
            // Als het veranderen van het e-mailadres is mislukt
            .addOnFailureListener { exception ->
                // Geef een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    // Methode om duplicatie te voorkomen
    private fun saveUserData(user: User, callback: (Result<Boolean>) -> Unit) {
        // Roep de juiste collectie op uit de database
        fbDatabase.collection("user")
            // Specificeer de document ID van de gebruiker
            .document(user.id)
            // Vervang de gegevens van de gebruiker in de database
            .set(user)
            // Als het opslaan van de gegevens is gelukt
            .addOnSuccessListener {
                // Geeft true terug als het opslaan is gelukt
                callback(Result.success(true))
            }
            // Als het opslaan van de gegevens is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding terug als het opslaan is mislukt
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
                // Maak een User object aan met de gegevens van de gebruiker
                val user = document.toObject(User::class.java)
                // Controleer of het document bestaat en de gebruiker niet null is
                if (document.exists() && user != null) {
                    // Zet de ID van de gebruiker gelijk aan de document ID
                    user.id = document.id
                    // Geef de gebruiker terug
                    callback(Result.success(user))
                } else {
                    // Als de gebruiker null is, geef een foutmelding terug
                    callback(Result.failure(Exception("Gebruiker data niet gevonden")))
                }
            }
            // Als het ophalen van de gebruiker is mislukt
            .addOnFailureListener { exception ->
                // Geef een foutmelding terug
                callback(Result.failure(exception))
            }
    }
}