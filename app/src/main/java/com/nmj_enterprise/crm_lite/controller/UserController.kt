package com.nmj_enterprise.crm_lite.controller

import android.content.Context
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.utils.ValidationUtils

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
    private fun checkUserInput(context: Context,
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
        return ValidationUtils.validateName(context, name) &&
                ValidationUtils.validatePhone(context, phone) &&
                ValidationUtils.validateEmail(context, email) &&
                ValidationUtils.validatePassword(context, password, editMode) &&
                ValidationUtils.validateWebsite(context, website) &&
                ValidationUtils.validateKvK(context, kvk) &&
                ValidationUtils.validateAddress(context, address) &&
                ValidationUtils.validateHouseNumber(context, houseNumber) &&
                ValidationUtils.validatePostalCode(context, postalCode) &&
                ValidationUtils.validatePlace(context, place) &&
                ValidationUtils.validateCountry(context, country) &&
                ValidationUtils.validateIban(context, iban) &&
                ValidationUtils.validateBtw(context, btw)

        }
    }