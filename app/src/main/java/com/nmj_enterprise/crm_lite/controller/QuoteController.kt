package com.nmj_enterprise.crm_lite.controller

import com.google.firebase.Timestamp
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.repository.QuoteRepository
import java.util.Calendar

class QuoteController {
    // Maak een instantie van de QuoteRepository aan, die databasebewerkingen uitvoert
    private val quoteRepository = QuoteRepository()

    // Functie om een lijst van offertes op te halen op basis van de gebruikers-ID
    fun getQuoteList(userId: String,
                     callback: (Result<List<Quote>>) -> Unit) {
        // Roep de getQuoteList-functie van de QuoteRepository aan om de offertes op te halen
        quoteRepository.getQuoteList(userId, callback)
    }

    // Functie om een lijst van offertes op te halen op basis van de klant-ID
    fun getQuoteListByCustomerId(userId: String,
                                 customerId: String,
                                 callback: (Result<List<Quote>>) -> Unit) {
        // Roep de functie van de QuoteRepository aan om de offertes op te halen
        quoteRepository.getQuoteListPerCustomer(userId, customerId, callback)
    }

    // Functie om een Offerte toe te voegen.
    fun addQuote(
        userId: String, // De ID van de gebruiker die de offerte aanmaakt
        customerId: String, // De ID van de klant waarvoor de offerte is
        template: String, // De sjabloon die voor de offerte wordt gebruikt
        createdDate: Timestamp, // De datum waarop de offerte is aangemaakt
        productQuantities: Map<String, Int>, // Een Map met de hoeveelheden van de producten
        // <ID, hoeveelheid>
        productPrices: Map<String, Double>, // Een Map met de prijzen van de producten
        // <ID, prijs>
        productTaxes: Map<String, Double>, // Een Map met de btw percentages van de producten
        // <ID, percentage>
        // Deze Maps zijn nodig om de subtotalen en totalen van de offerte te berekenen
        callback: (Result<Quote>) -> Unit
    ) {
        // Bereken het subtotaal, door de hoeveelheid te vermenigvuldigen met de prijs.
        // entries.sumOf(), telt de waarden van de Map op.
        val subtotal = productQuantities.entries.sumOf { (productId, quantity) ->
            quantity * (productPrices[productId] ?: 0.0) // Als de prijs niet bestaat, gebruik 0.0
        }
        // Bereken het totaal, door de hoeveelheid te vermenigvuldigen met de prijs en de btw.
        val total = productQuantities.entries.sumOf { (productId, quantity) ->
            // Als de prijs of btw niet bestaat, gebruik 0.0
            // De berekening is als volgt: Je vermenigvuldigt de hoeveelheid producten met de prijs
            // en vervolgens ook met het btw percentage / 100, want procenten.
            quantity * (productPrices[productId] ?: 0.0) * (1 + (productTaxes[productId] ?: 0.0) / 100)
        }

        // Hier wordt de vervaldatum van de offerte berekend in een aparte methode.
        val expirationDate = getExpirationDate(createdDate)

        // Maak een nieuwe offerte aan met de gegevens die zijn opgegeven.
        val newQuote = Quote(
            id = "", // De ID van de offerte wordt automatisch gegenereerd door de database
            userId = userId,
            customerId = customerId,
            template = template,
            createdDate = createdDate,
            expirationDate = expirationDate,
            productQuantities = productQuantities,
            subtotal = subtotal,
            total = total
        )
        // Probeer de offerte toe te voegen aan de database.
        try {
            return quoteRepository.addQuote(newQuote, callback)
        // Als er een fout optreedt, geef de fout door aan de callback.
        } catch (e: Exception) {
            callback(Result.failure(e))
        }
    }

    // Functie om een offerte te verwijderen op basis van de offerte-ID
    fun deleteQuote(quoteId: String, callback: (Result<Boolean>) -> Unit) {
        quoteRepository.deleteQuote(quoteId, callback)
    }

    // Functie om de vervaldatum van de offerte te berekenen, neemt de aanmaakdatum als parameter
    private fun getExpirationDate(createdDate: Timestamp) : Timestamp {
        // Maak een Calendar-object aan om de datum te manipuleren
        val calendar = Calendar.getInstance()
        // Stel de tijd van het Calendar-object in op de aanmaakdatum van de offerte
        calendar.time = createdDate.toDate()
        // Voeg 30 dagen toe aan de aanmaakdatum om de vervaldatum te berekenen
        calendar.add(Calendar.DAY_OF_MONTH, 30)
        // Zet de tijd van het Calendar-object om naar een Timestamp-object en geef het terug
        return Timestamp(calendar.time)
    }
}