package com.nmj_enterprise.crm_lite.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nmj_enterprise.crm_lite.model.Customer

class CustomerRepository {
    // Referentie naar de Firestore-database
    private val fbDatabase = Firebase.firestore

    // Functie om een lijst van klanten op te halen op basis van userId
    fun getCustomerList(userId: String, callback: (Result<List<Customer>>) -> Unit) {
        // Hier wordt de collectie "customer" opgevraagd
        fbDatabase.collection("customer")
            // En gefilterd op basis van userId
            .whereEqualTo("userId", userId)
            // Hier worden de gegevens van de collectie opgehaald
            .get()
            // Als het ophalen succesvol is,
            .addOnSuccessListener { result ->
                // Dan worden de gegevens omgezet naar een lijst van Customer-objecten
                val customerList = result.map { document ->
                    // Hier wordt elke regel omgezet naar een Customer-object
                    val customer = document.toObject(Customer::class.java)
                    // Hier wordt de id van het document aan het Customer-object toegevoegd
                    // Dit is nodig om later de klant te kunnen updaten of verwijderen
                    customer.id = document.id
                    // En wordt het Customer-object teruggegeven
                    // Dit is geen return, want anders zou hij proberen getCustomerList te returnen
                    customer
                }
                // En wordt het resultaat teruggegeven via de callback
                callback(Result.success(customerList))
            }
            // Als er een fout optreedt, wordt het resultaat met de fout teruggegeven
            .addOnFailureListener { exception ->
                // Hier wordt de fout gelogd
                callback(Result.failure(exception))
            }
    }

    // Functie om een klant toe te voegen aan de database
    fun addCustomer(customer: Customer, callback: (Result<Boolean>) -> Unit) {
        // Hier wordt de collectie "customer" opgevraagd
        fbDatabase.collection("customer")
            // Hier wordt de klant toegevoegd aan de collectie
            .add(customer)
            // Als het toevoegen succesvol is,
            .addOnSuccessListener { result ->
                // Dan wordt het resultaat teruggegeven via de callback
                customer.id = result.id
                callback(Result.success(true))
            }
            // Als er een fout optreedt, wordt het resultaat met de fout teruggegeven
            .addOnFailureListener { exception ->
                // Hier wordt de fout gelogd
                callback(Result.failure(exception))
            }
    }

    // Functie om een klant te updaten in de database
    fun updateCustomer(customer: Customer, callback: (Result<Boolean>) -> Unit) {
        // Hier wordt de collectie "customer" opgevraagd
        fbDatabase.collection("customer")
            // Hier wordt de klant toegevoegd aan de collectie
            .document(customer.id)
            // Hier wordt de klant geüpdatet in de collectie
            .set(customer)
            // Als het toevoegen succesvol is,
            .addOnSuccessListener {
                // Dan wordt het resultaat teruggegeven via de callback
                callback(Result.success(true))
            }
            // Als er een fout optreedt, wordt het resultaat met de fout teruggegeven
            .addOnFailureListener { exception ->
                // Hier wordt de fout gelogd
                callback(Result.failure(exception))
            }
    }

    // Functie om een klant te verwijderen uit de database
    fun deleteCustomer(customerId: String, callback: (Result<Boolean>) -> Unit) {
        // Hier wordt de collectie "customer" opgevraagd
        fbDatabase.collection("customer")
            // Dit verwijst naar het document dat moet worden verwijderd
            .document(customerId)
            // Hier wordt de klant verwijderd uit de collectie
            .delete()
            // Als het verwijderen succesvol is,
            .addOnSuccessListener {
                // Dan wordt het resultaat 'true' teruggegeven via de callback
                callback(Result.success(true))
            }
            // Als er een fout optreedt, wordt het resultaat met de fout teruggegeven
            .addOnFailureListener { exception ->
                // Hier wordt de fout gelogd
                callback(Result.failure(exception))
            }
    }

    // Functie om een klant op te halen uit de database op basis van klant-id
    fun getCustomerById(customerId: String, callback: (Result<Customer>) -> Unit) {
        // Kijk of de klant-id niet leeg is
        if (customerId.isEmpty()) {
            // Als de klant-id leeg is, wordt er een fout teruggegeven via de callback
            throw IllegalArgumentException("Customer ID mag niet leeg zijn")
        }
        // Hier wordt de collectie "customer" opgevraagd
        fbDatabase.collection("customer")
            // Hier wordt de klant opgehaald uit de collectie
            .document(customerId)
            // Hier wordt de gegevens van de collectie opgehaald
            .get()
            // Als het ophalen succesvol is,
            .addOnSuccessListener { document ->
                // Zet de gegevens omgezet naar een Customer-object
                val customer = document.toObject(Customer::class.java)
                // Controleer of het document bestaat en de klant bestaat
                if (document.exists() && customer != null) {
                    // Hier wordt de id van het document aan het Customer-object toegevoegd
                    customer.id = document.id
                    // En wordt het resultaat teruggegeven via de callback
                    callback(Result.success(customer))
                } else {
                    // Als het Customer-object null is, wordt er een fout teruggegeven via de callback
                    callback(Result.failure(Exception("Klant niet kunnen ophalen")))
                }
            }
            // Als er een fout optreedt,
            .addOnFailureListener { exception ->
                // Wordt er een fout teruggegeven via de callback
                callback(Result.failure(exception))
            }
    }
}