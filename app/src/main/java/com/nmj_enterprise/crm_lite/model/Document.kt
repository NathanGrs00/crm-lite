package com.nmj_enterprise.crm_lite.model

// Klasse die gegevens van een document representeren.
class Document(val id: String, // Unieke identificatie (Firebase maakt een String aan, geen Int als ID).
               val userId: String, // Gebruikers ID om het document to koppelen aan een gebruiker die hem aanmaakt.
               val customerId: String, // Maar ook aan een klant om te weergeven.
               val type: String,
               val url: String) { // Pad waar het document te vinden is.
}