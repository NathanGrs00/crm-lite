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
                val quoteList = result.map { document ->
                    val quote = document.toObject(Quote::class.java)
                    quote.id = document.id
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
                if (result.isEmpty) {
                    Log.d("QuoteRepository", "No quotes found for userId: $userId and customerId: $customerId")
                } else {
                    Log.d("QuoteRepository", "Quotes found: ${result.documents}")
                }
                // Maakt een lijst aan en vult deze met de offertes
                val quoteList = result.map { document ->
                    val quote = document.toObject(Quote::class.java)
                    quote.id = document.id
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
                // Geeft de nieuwe offerte terug
                newQuote.id = result.id
                callback(Result.success(newQuote))
            }
            // Als het toevoegen van de offerte is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    // Update een bestaande offerte in de database
    fun updateQuote(quote: Quote, callback: (Result<Boolean>) -> Unit) {
        // Update een bestaande offerte in de database
        fbDatabase.collection("quote").document(quote.id)
            .set(quote)
            // Als het updaten van de offerte is gelukt
            .addOnSuccessListener {
                // Geeft true terug als het updaten is gelukt
                callback(Result.success(true))
            }
            // Als het updaten van de offerte is mislukt
            .addOnFailureListener { exception ->
                // Geeft false terug als het updaten is mislukt
                callback(Result.failure(exception))
            }
    }

    // Verwijder een offerte uit de database
    fun deleteQuote(quoteId: String, callback: (Result<Boolean>) -> Unit) {
        // Verwijder een offerte uit de database
        fbDatabase.collection("quote").document(quoteId)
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

    // Haal een offerte op uit de database op basis van het ID
    fun getQuoteById(quoteId: String, callback: (Result<Quote>) -> Unit) {
        // Haal een offerte op uit de database op basis van het ID
        fbDatabase.collection("quote").document(quoteId)
            .get()
            // Als het ophalen van de offerte is gelukt
            .addOnSuccessListener { document ->
                // Geeft de offerte terug
                val quote = document.toObject(Quote::class.java)
                if (quote != null) {
                    callback(Result.success(quote))
                } else {
                    callback(Result.failure(Exception("Offerte niet gevonden")))
                }
            }
            // Als het ophalen van de offerte is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    // Haal een offerte op uit de database op basis van de naam (voor zoekfunctie)
    fun getQuoteByName(quoteName: String, callback: (Result<Quote>) -> Unit) {
        // Haal de collectie "quote" op uit de database
        fbDatabase.collection("quote")
            // Vergelijkt de naam met de naam in de database
            .whereEqualTo("name", quoteName)
            // Haal de offerte op
            .get()
            // Als het ophalen van de offerte is gelukt
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    callback(Result.failure(Exception("Offerte niet gevonden")))
                } else {
                    val quote = result.documents[0].toObject(Quote::class.java)
                    if (quote != null) {
                        callback(Result.success(quote))
                    } else {
                        callback(Result.failure(Exception("Offerte niet gevonden")))
                    }
                }
            }
            // Als het ophalen van de offerte is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding terug
                callback(Result.failure(exception))
            }
    }
}