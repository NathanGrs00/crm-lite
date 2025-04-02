package com.nmj_enterprise.crm_lite.model

import com.google.firebase.Timestamp

// Klasse die gegevens van een document representeren.
class Document {
    // Unieke identificatie (Firebase maakt een String aan, geen Int als ID).
    val id: String = ""
    // Gebruikers ID om het document to koppelen aan een gebruiker die hem aanmaakt.
    val userId: String = ""
    // Maar ook aan een klant om te weergeven.
    val customerId: String = ""
    // Type document, zoals .pdf, .docx, .txt
    val type: String = ""
    // Tijdstip waarom het document is aangemaakt in het systeem.
    val createdDate: Timestamp = Timestamp.now()
    // Pad waar het document te vinden is.
    val url: String = ""
}