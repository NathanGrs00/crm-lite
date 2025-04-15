package com.nmj_enterprise.crm_lite.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nmj_enterprise.crm_lite.model.Customer

class CustomerRepository {
    // Referentie naar de Firestore-database
    val fbDatabase = Firebase.firestore

    // Functie om een klant toe te voegen aan de database
    fun getCustomerList(userId: String, callback: (Result<List<Customer>>) -> Unit) {
        // Hier wordt de collectie "customer" opgevraagd
        fbDatabase.collection("customer")
            // Hier wordt de collectie "customer" opgevraagd en gefilterd op basis van userId
            .whereEqualTo("userId", userId)
            // Hier wordt de gegevens van de collectie opgehaald
            .get()
            // Als het ophalen succesvol is,
            .addOnSuccessListener { result ->
                // Dan worden de gegevens omgezet naar een lijst van Customer-objecten
                val customerList = result.map { it.toObject(Customer::class.java) }
                // En wordt het resultaat teruggegeven via de callback
                callback(Result.success(customerList))
            }
            // Als er een fout optreedt, wordt het resultaat met de fout teruggegeven
            .addOnFailureListener { exception ->
                // Hier wordt de fout gelogd
                callback(Result.failure(exception))
            }
    }
}