package com.nmj_enterprise.crm_lite.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nmj_enterprise.crm_lite.model.Customer

class CustomerRepository {
    // Referentie naar de Firestore-database
    private val fbDatabase = Firebase.firestore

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
                val customerList = result.map { document ->
                    val customer = document.toObject(Customer::class.java)
                    customer.id = document.id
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

    fun getCustomerById(customerId: String, callback: (Result<Customer>) -> Unit) {
        if (customerId.isEmpty()) {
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
                // Dan wordt er gecontroleerd of het document bestaat
                if (document.exists()) {
                    // Als het document bestaat, wordt het omgezet naar een Customer-object
                    val customer = document.toObject(Customer::class.java)
                    // Als het Customer-object niet null is,
                    if (customer != null) {
                        customer.id = document.id
                        // En wordt het resultaat teruggegeven via de callback
                        callback(Result.success(customer))
                    } else {
                        // Als het Customer-object null is, wordt er een fout teruggegeven via de callback
                        callback(Result.failure(Exception("Klant niet kunnen ophalen")))
                    }
                } else {
                    // Als het document niet bestaat, wordt er een fout teruggegeven via de callback
                    callback(Result.failure(Exception("Klant niet gevonden")))
                }
            }
            // Als er een fout optreedt,
            .addOnFailureListener { exception ->
                // Wordt er een fout teruggegeven via de callback
                callback(Result.failure(exception))
            }
    }

    fun getCustomerByName(name: String, userId: String, callback: (Result<List<Customer>>) -> Unit) {
        // Hier wordt de collectie "customer" opgevraagd
        fbDatabase.collection("customer")
            // Filteren op basis van userId
            .whereEqualTo("userId", userId)
            // Filteren op basis van naam
            .whereEqualTo("name", name)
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