package com.nmj_enterprise.crm_lite.model

// Klasse die de gegevens van een gebruiker representeert
class User {
    // Unieke identificatie (Firebase maakt een String aan, geen Int als ID).
    val id: String = ""

    // Om een gebruiker te koppelen aan een super-admin account.
    val adminId: String = ""

    // Bedrijfsnaam
    val companyName: String = ""

    // Inloggegevens
    val email: String = ""
    val password: String = "" // (mogelijk later nog hashen)

    // Contactgegevens
    val phone: String = ""
    val website: String = ""

    // Adresgegevens
    val street: String = ""
    val houseNumber: String = ""
    val place: String = ""
    val postalCode: String = ""
    val country: String = ""

    // Bedrijfsgegevens
    val kvkNumber: String = ""
    val btwNumber: String = "" // (belastingsnummer)
    val ibanNumber: String = ""

    // De URL van het bedrijfslogo of foto van de gebruiker.
    val logoUrl: String = ""
}