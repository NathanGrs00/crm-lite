package com.nmj_enterprise.crm_lite.model

import com.google.firebase.Timestamp

// Klasse die de gegevens van een offerte representeert
class Quote {
    // Unieke identificatie (Firebase maakt een String aan, geen Int als ID).
    val id: String = ""

    // Referentie ID's om de offerte te koppelen aan de maker en de klant.
    val userId: String = ""
    val customerId: String = ""

    // Sjabloonsoort, dit zal voor nu 'Standaard' zijn, maar uitbreiding dus mogelijk.
    val template: String = ""

    // Datum wanneer de offerte is aangemaakt.
    val createdDate: Timestamp = Timestamp.now()
    // Datum tot wanneer de offerte geldig is.
    val expirationDate: Timestamp = Timestamp.now()

    // De lijst van producten die in de offerte zijn opgenomen
    val products: List<Product> = emptyList()

    // Het subtotaal van de offerte (de prijs zonder belasting)
    val subtotal: Double = 0.0

    // Het totaalbedrag van de offerte (inclusief belasting)
    val total: Double = 0.0

    // De URL naar de PDF-versie van de offerte.
    val pdf_url: String = ""
}
