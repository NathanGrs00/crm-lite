package com.nmj_enterprise.crm_lite.model

// Klasse die gegevens van een beheerder representeert.
class Admin {
    // Unieke identificatie.
    // (Er is voor String gekozen i.p.v. Int, omdat firebase een String aanmaakt als ID).
    val id: String = ""
    // Inloggegevens
    // Variabele moeten geinstantieerd worden, daarom de lege haakjes.
    val email: String = ""
    val password: String = ""
}