package com.nmj_enterprise.crm_lite.controller

import android.content.Context
import android.widget.Toast
import com.nmj_enterprise.crm_lite.model.User

class UserController {

    // Functie om een nieuwe gebruiker aan te maken
    fun createUserFromInput(
        context: Context,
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
        logoUrl: String
    ): User? {
        // Controleer of de invoer geldig is
        if (!checkUserInput(context, name, phone, email,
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
            logoUrl = logoUrl
        )
    }

    // Functie om de invoer van de gebruiker te controleren
    fun checkUserInput(context: Context,
                       name: String,
                       phone: String,
                       email: String,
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
                showError(context, "Name is required")
                false
            }
            name.length > 30 -> {
                showError(context, "Name is too long")
                false
            }
            phone.isEmpty() -> {
                showError(context, "Phone number is required")
                false
            }
            phone.length > 15 -> {
                showError(context, "Phone number is too long")
                false
            }
            !phone.all { it.isDigit() } -> {
                showError(context, "Phone number should only contain digits")
                false
            }
            email.isEmpty() -> {
                showError(context, "Email is required")
                false
            }
            email.length > 50 -> {
                showError(context, "Email is too long")
                false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                showError(context, "Invalid email format")
                false
            }
            !android.util.Patterns.WEB_URL.matcher(website).matches() -> {
                showError(context, "Invalid phone number format")
                false
            }
            address.isEmpty() -> {
                showError(context, "Address is required")
                false
            }
            address.length > 50 -> {
                showError(context, "Address is too long")
                false
            }
            houseNumber.isEmpty() -> {
                showError(context, "House number is required")
                false
            }
            houseNumber.length > 6 -> {
                showError(context, "House number is too long")
                false
            }
            postalCode.isEmpty() -> {
                showError(context, "Postal code is required")
                false
            }
            postalCode.length > 8 -> {
                showError(context, "Postal code is too long")
                false
            }
            !postalCode.matches(Regex("^[0-9]{4}[A-Z]{2}\$")) -> {
                showError(context, "Invalid postal code format")
                false
            }
            place.isEmpty() -> {
                showError(context, "Place is required")
                false
            }
            place.length > 30 -> {
                showError(context, "Place is too long")
                false
            }
            country.isEmpty() -> {
                showError(context, "Country is required")
                false
            }
            country.length > 30 -> {
                showError(context, "Country is too long")
                false
            }
            !country.all { it.isLetter() || it.isWhitespace() } -> {
                showError(context, "Country should only contain letters")
                false
            }
            iban.isEmpty() -> {
                showError(context, "IBAN is required")
                false
            }
            iban.length > 34 -> {
                showError(context, "IBAN is too long")
                false
            }
            !iban.matches(Regex("^[A-Z]{2}[0-9]{2}[A-Z0-9]{1,30}\$")) -> {
                showError(context, "Invalid IBAN format")
                false
            }
            btw.isEmpty() -> {
                showError(context, "BTW number is required")
                false
            }
            btw.length > 15 -> {
                showError(context, "BTW number is too long")
                false
            }
            btw.any {it.isLetter()} -> {
                showError(context, "BTW number should not contain letters")
                false
            }
            !kvk.all { it.isDigit() } -> {
                showError(context, "KVK number should only contain digits")
                false
            }
            // als alles goed is, dan geef je true terug
            else -> {
                true
            }
        }
    }



    private fun showError(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}