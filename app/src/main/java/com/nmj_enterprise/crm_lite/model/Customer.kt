package com.nmj_enterprise.crm_lite.model

// Klasse om gegevens van een klant te representeren.
class Customer {
    // Unieke identificatie. (Firebase maakt een String aan, geen Int als ID)
    val id: String = ""
    // Gebruikers id, om ervoor te zorgen dat de klant niet globaal is, maar van een gebruiker.
    val userId: String = ""
    val fullName: String = ""
    // Contactgegevens
    val phone: String = ""
    val email: String = ""
    // Adresgegevens
    val street: String = ""
    val houseNumber: String = ""
    val place: String = ""
    val postalCode: String = ""
    val country: String = ""
    // Optionele kvk-nummer optie (voor bedrijfsmatige klanten)
    val kvkNumber: String? = null
    // Betalingsmanier (Requirement van opdrachtgever)
    val paymentMethod: String = ""
    //Notities opgeslagen in een string.
    val notes: String = ""
}