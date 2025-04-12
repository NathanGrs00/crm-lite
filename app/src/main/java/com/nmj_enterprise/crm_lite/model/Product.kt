package com.nmj_enterprise.crm_lite.model

// Klasse die gegevens van een product representeert.
class Product(val id: String = "", // Unieke identificatie (Firebase maakt een String aan, geen Int als ID).
              val userId: String = "", // Gebruikers ID om het product to koppelen aan een gebruiker die hem aanmaakt.
              val name: String = "", // Naam van het product.
              val description: String = "", // Omschrijving van het product.
              val price: Double = 0.0,  // Prijs en btw percentage, allebei in Double, om later mee te kunnen rekenen.
              val tax: Double = 0.0) {

    override fun toString(): String {
        return "Product(id='$id', userId='$userId', name='$name', description='$description', price=$price, tax=$tax)"
    }
}