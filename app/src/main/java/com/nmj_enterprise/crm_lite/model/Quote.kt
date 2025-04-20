package com.nmj_enterprise.crm_lite.model

import com.google.firebase.Timestamp

// Klasse die de gegevens van een offerte representeert
class Quote(var id: String = "", // Unieke identificatie (Firebase maakt een String aan, geen Int als ID).
            var userId: String = "", // Referentie ID's om de offerte te koppelen aan de maker en de klant.
            var customerId: String = "",
            var template: String = "", // Sjabloonsoort, dit zal voor nu 'Standaard' zijn, maar uitbreiding dus mogelijk.
            var createdDate: Timestamp = Timestamp.now(), // Datum wanneer de offerte is aangemaakt.
            var expirationDate: Timestamp = Timestamp.now(),  // Datum tot wanneer de offerte geldig is.
            var lineItems: List<QuoteLine> = emptyList(), // De lijst van productregels die in de offerte zijn opgenomen
            var subtotal: Double = 0.0, // Het subtotaal van de offerte (de prijs zonder belasting)
            var total: Double = 0.0, // Het totaalbedrag van de offerte (inclusief belasting)
            var pdf_url: String = ""){ // De URL naar de PDF-versie van de offerte.

    override fun toString(): String {
        return "Quote(id='$id', userId='$userId', customerId='$customerId', template='$template', createdDate=$createdDate, expirationDate=$expirationDate, lineItems=$lineItems, subtotal=$subtotal, total=$total, pdf_url='$pdf_url')"
    }
}
