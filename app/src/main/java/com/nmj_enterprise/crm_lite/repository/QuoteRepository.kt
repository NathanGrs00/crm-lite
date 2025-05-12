package com.nmj_enterprise.crm_lite.repository

import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nmj_enterprise.crm_lite.model.Quote

class QuoteRepository {
    // Referentie naar de Firestore database instance
    private val fbDatabase = Firebase.firestore

    // Haal de lijst van offertes op uit de database
    fun getQuoteList(userId: String, callback: (Result<List<Quote>>) -> Unit) {
        // Haal de collectie "quote" op uit de database
        fbDatabase.collection("quote")
            // Vergelijkt de userId met de userId in de database
            .whereEqualTo("userId", userId)
            // Haal de offertes op
            .get()
            // Als het ophalen van de offertes is gelukt
            .addOnSuccessListener { result ->
                // Maak een lijst aan en vul deze met de offertes
                val quoteList = result.map { document ->
                    // Elk document in de lijst wordt omgezet naar een Quote object
                    val quote = document.toObject(Quote::class.java)
                    // Voeg het document ID toe aan het Quote object
                    // Dit is belangrijk voor het updaten en verwijderen van de offerte
                    quote.id = document.id
                    // Geef het Quote object terug
                    quote
                }
                // Geeft de lijst van offertes terug
                callback(Result.success(quoteList))
            }
            // Als het ophalen van de offertes is mislukt
            .addOnFailureListener { exception ->
                // Geef een foutmelding weer
                callback(Result.failure(exception))
            }
    }

    // Haal alle offertes op voor een specifieke klant
    fun getQuoteListPerCustomer(
        userId: String,
        customerId: String,
        callback: (Result<List<Quote>>) -> Unit
    ) {
        // Haal de offertes op uit de database waar de userId en customerId overeenkomen
        fbDatabase.collection("quote")
            .whereEqualTo("userId", userId)
            .whereEqualTo("customerId", customerId)
            .get()
            // Als het ophalen van de offertes is gelukt
            .addOnSuccessListener { result ->
                // Maakt een lijst aan en vult deze met de offertes
                val quoteList = result.map { document ->
                    // Elk document in de lijst wordt omgezet naar een Quote object
                    val quote = document.toObject(Quote::class.java)
                    // Voeg het document ID toe aan het Quote object
                    // Dit is belangrijk voor het updaten en verwijderen van de offerte
                    quote.id = document.id
                    // Geef het Quote object terug
                    quote
                }
                // Geeft de lijst van offertes terug
                callback(Result.success(quoteList))
            }
            // Als het ophalen van de offertes is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding weer
                callback(Result.failure(exception))
            }
    }

    // Voeg een nieuwe offerte toe aan de database
    fun addQuote(newQuote: Quote, callback: (Result<Quote>) -> Unit) {
        // Voeg een nieuwe offerte toe aan de database
        fbDatabase.collection("quote")
            .add(newQuote)
            // Als het toevoegen van de offerte is gelukt
            .addOnSuccessListener { result ->
                // zet de ID van het resultaat in de nieuwe offerte
                // Dit is belangrijk voor het updaten en verwijderen van de offerte
                newQuote.id = result.id
                // Geeft de nieuwe offerte terug
                callback(Result.success(newQuote))
            }
            // Als het toevoegen van de offerte is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    // Verwijder een offerte uit de database
    fun deleteQuote(quoteId: String, callback: (Result<Boolean>) -> Unit) {
        // Haal de collectie "quote" op uit de database
        fbDatabase.collection("quote")
            // Specificeer het document dat je wilt verwijderen
            .document(quoteId)
            // Verwijder het document
            .delete()
            // Als het verwijderen van de offerte is gelukt
            .addOnSuccessListener {
                // Geeft true terug als het verwijderen is gelukt
                callback(Result.success(true))
            }
            // Als het verwijderen van de offerte is mislukt
            .addOnFailureListener { exception ->
                // Geeft false terug als het verwijderen is mislukt
                callback(Result.failure(exception))
            }
    }
}