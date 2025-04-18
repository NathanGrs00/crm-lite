package com.nmj_enterprise.crm_lite.controller

import android.content.Context
import android.widget.Toast
import com.nmj_enterprise.crm_lite.model.User

class UserController {

    // Functie om een nieuwe gebruiker aan te maken
    fun createUserFromInput(
        context: Context,
        editMode: Boolean,
        id: String = "",
        adminId: String = "1",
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
        logoUrl: String?
    ): User? {
        // Als de logoUrl null is, geef dan een lege string terug
        val safelogoUrl = logoUrl ?: ""

        // Controleer of de invoer geldig is
        if (!checkUserInput(context, editMode, name, phone, email, password,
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
            licenseKey = "Standaardlicentie",
            logoUrl = safelogoUrl
        )
    }

    // Functie om de invoer van de gebruiker te controleren
    fun checkUserInput(context: Context,
                       editMode: Boolean,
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
                       btw: String): Boolean {
        // Wanneer een van de volgende cases waar is, dan is de invoer ongeldig
        return when {
            name.isEmpty() -> {
                showError(context, "Naam is verplicht")
                false
            }
            name.length > 30 -> {
                showError(context, "Naam is te lang")
                false
            }
            phone.isEmpty() -> {
                showError(context, "Telefoonnummer is verplicht")
                false
            }
            phone.length > 15 -> {
                showError(context, "Telefoonnummer is te lang")
                false
            }
            !phone.all { it.isDigit() } -> {
                showError(context, "Telefoonnummer mag alleen cijfers bevatten")
                false
            }
            email.isEmpty() -> {
                showError(context, "E-mailadres is verplicht")
                false
            }
            email.length > 50 -> {
                showError(context, "E-mailadres is te lang")
                false
            }
            (!editMode && password.isEmpty()) -> {
                showError(context, "Wachtwoord is verplicht")
                false
            }
            (password.isNotEmpty() && password.length < 6) -> {
                showError(context, "Wachtwoord moet minimaal 6 tekens lang zijn")
                false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                showError(context, "Ongeldig e-mailadresformaat")
                false
            }
            !android.util.Patterns.WEB_URL.matcher(website).matches() -> {
                showError(context, "Ongeldig telefoonnummerformaat")
                false
            }
            address.isEmpty() -> {
                showError(context, "Adres is verplicht")
                false
            }
            address.length > 50 -> {
                showError(context, "Adres is te lang")
                false
            }
            houseNumber.isEmpty() -> {
                showError(context, "Huisnummer is verplicht")
                false
            }
            houseNumber.length > 6 -> {
                showError(context, "Huisnummer is te lang")
                false
            }
            postalCode.isEmpty() -> {
                showError(context, "Postcode is verplicht")
                false
            }
            postalCode.length > 8 -> {
                showError(context, "Postcode is te lang")
                false
            }
            !postalCode.matches(Regex("^[0-9]{4}[A-Z]{2}\$")) -> {
                showError(context, "Ongeldig postcodeformaat")
                false
            }
            place.isEmpty() -> {
                showError(context, "Plaats is verplicht")
                false
            }
            place.length > 30 -> {
                showError(context, "Plaats is te lang")
                false
            }
            country.isEmpty() -> {
                showError(context, "Land is verplicht")
                false
            }
            country.length > 30 -> {
                showError(context, "Land is te lang")
                false
            }
            !country.all { it.isLetter() || it.isWhitespace() } -> {
                showError(context, "Land mag alleen letters bevatten")
                false
            }
            iban.isEmpty() -> {
                showError(context, "IBAN is verplicht")
                false
            }
            iban.length > 34 -> {
                showError(context, "IBAN is te lang")
                false
            }
            !iban.matches(Regex("^[A-Z]{2}[0-9]{2}[A-Z0-9]{1,30}\$")) -> {
                showError(context, "Ongeldig IBAN-formaat")
                false
            }
            btw.isEmpty() -> {
                showError(context, "BTW-nummer is verplicht")
                false
            }
            btw.length > 15 -> {
                showError(context, "BTW-nummer is te lang")
                false
            }
            btw.any { it.isLetter() } -> {
                showError(context, "BTW-nummer mag geen letters bevatten")
                false
            }
            !kvk.all { it.isDigit() } -> {
                showError(context, "KVK-nummer mag alleen cijfers bevatten")
                false
            }
            else -> {
                true
            }
        }
    }



    private fun showError(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}