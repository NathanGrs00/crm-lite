package com.nmj_enterprise.crm_lite.model

// Klasse die gegevens van een product representeert.
class Product(var id: String = "", // Unieke identificatie (Firebase maakt een String aan, geen Int als ID).
              var userId: String = "", // Gebruikers ID om het product to koppelen aan een gebruiker die hem aanmaakt.
              var name: String = "", // Naam van het product.
              var description: String = "", // Omschrijving van het product.
              var price: Double = 0.0,  // Prijs en btw percentage, allebei in Double, om later mee te kunnen rekenen.
              var tax: Double = 0.0) {

    override fun toString(): String {
        return "Product(id='$id', userId='$userId', name='$name', description='$description', price=$price, tax=$tax)"
    }
}