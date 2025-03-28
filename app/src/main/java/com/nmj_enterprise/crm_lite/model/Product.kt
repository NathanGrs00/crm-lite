package com.nmj_enterprise.crm_lite.model

// Klasse die gegevens van een product representeert.
class Product {
    // Unieke identificatie (Firebase maakt een String aan, geen Int als ID).
    val id: String = ""

    // Gebruikers ID om het product to koppelen aan een gebruiker die hem aanmaakt.
    val userId: String = ""

    // Naam van het product.
    val name: String = ""

    // Omschrijving van het product.
    val description: String = ""

    // Prijs en btw percentage, allebei in Double, om later mee te kunnen rekenen.
    val price: Double = 0.0
    val tax: Double = 0.0
}