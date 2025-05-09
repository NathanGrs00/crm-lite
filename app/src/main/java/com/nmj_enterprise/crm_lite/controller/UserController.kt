package com.nmj_enterprise.crm_lite.controller

import android.content.Context
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.utils.ValidationUtils

class UserController {
    // Functie om een nieuwe gebruiker aan te maken
    fun createUserFromInput(
        context: Context, // Context is nodig voor toegang tot resources
        editMode: Boolean, // Waar of niet waar, afhankelijk van aanmaken of bewerken
        id: String = "", // id wordt automatisch aangemaakt
        adminId: String = "1", // adminId is standaard 1, momenteel wordt dit niet gebruikt,
        // maar voor als er in de toekomst meerdere admins komen, is dit nodig.
        name: String,
        phone: String,
        email: String,
        password: String,
        website: String,
        kvk: String,
        address: String,
        houseNumber: String,
        postalCode: String,
        place: String,
        country: String,
        iban: String,
        btw: String,
        logoUrl: String? // Optioneel, dit kan null zijn
    ): User? {
        // Controleer of de invoer geldig is
        if (!ValidationUtils.checkUserInput(context, editMode, name, phone, email, password,
                            website, kvk, address,
                            houseNumber, postalCode, place,
                            country, iban, btw)) {
            // Als de invoer ongeldig is, geef dan null terug
            return null
        }

        // Zo niet, dan maak je een nieuwe gebruiker aan, die je teruggeeft
        return User(
            id = id,
            adminId = adminId,
            companyName = name,
            email = email,
            password = password,
            phone = phone,
            website = website,
            street = address,
            houseNumber = houseNumber,
            postalCode = postalCode,
            place = place,
            country = country,
            kvkNumber = kvk,
            btwNumber = btw,
            ibanNumber = iban,
            licenseKey = "Standaardlicentie", // Licentie is standaard,
            // omdat de functionaliteit nog niet is geïmplementeerd, maar in de toekomst is dit handig.
            logoUrl = logoUrl ?: ""
        )
    }
}