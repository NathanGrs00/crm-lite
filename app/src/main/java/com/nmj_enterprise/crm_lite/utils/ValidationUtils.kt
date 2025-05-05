package com.nmj_enterprise.crm_lite.utils

import android.content.Context
import android.widget.Toast

object ValidationUtils {

    fun checkUserInput(
        context: Context,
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
        btw: String
    ): Boolean {
        return validateName(context, name) &&
                validatePhone(context, phone) &&
                validateEmail(context, email) &&
                validatePassword(context, password, editMode) &&
                validateWebsite(context, website) &&
                validateKvK(context, kvk) &&
                validateAddress(context, address) &&
                validateHouseNumber(context, houseNumber) &&
                validatePostalCode(context, postalCode) &&
                validatePlace(context, place) &&
                validateCountry(context, country) &&
                validateIban(context, iban) &&
                validateBtw(context, btw)
    }

    fun validateProduct(
        context: Context,
        name: String,
        description: String,
        price: Double,
        tax: Double
    ): Boolean {
        return validateProductName(context, name) &&
                validateProductDescription(context, description) &&
                validateProductPrice(context, price) &&
                validateProductTax(context, tax)
    }

    fun validateCustomer(
        context: Context,
        name: String,
        email: String,
        phone: String,
        street: String,
        houseNumber: String,
        place: String,
        postalCode: String,
        country: String,
        kvkNumber: String?,
        paymentMethod: String,
        notes: String,
        logoUrl: String
    ): Boolean {
        return validateName(context, name) &&
                validateEmail(context, email) &&
                validatePhone(context, phone) &&
                validateStreet(context, street) &&
                validateHouseNumber(context, houseNumber) &&
                validatePlace(context, place) &&
                validatePostalCode(context, postalCode) &&
                validateCountry(context, country) &&
                validateKvK(context, kvkNumber) &&
                validatePaymentMethod(context, paymentMethod) &&
                validateNotes(context, notes) &&
                validateLogoUrl(context, logoUrl)
    }

    private fun validateStreet(context: Context, street: String): Boolean {
        return when {
            street.isEmpty() -> {
                showError(context, "Straat is verplicht")
                false
            }
            street.length > 50 -> {
                showError(context, "Straat is te lang")
                false
            }
            else -> true
        }
    }

    private fun validatePaymentMethod(context: Context, paymentMethod: String): Boolean {
        return when {
            paymentMethod.isEmpty() -> {
                showError(context, "Betaalmethode is verplicht")
                false
            }
            else -> true
        }
    }

    private fun validateNotes(context: Context, notes: String): Boolean {
        return when {
            notes.length > 400 -> {
                showError(context, "Notities mogen maximaal 400 tekens bevatten")
                false
            }
            else -> true
        }
    }

    private fun validateKvK(context: Context, kvkNumber: String?): Boolean {
        return when {
            kvkNumber.isNullOrBlank() -> true // Optional field
            !kvkNumber.matches(Regex("^[0-9]{8}$")) -> {
                showError(context, "Ongeldig KVK-nummer")
                false
            }
            else -> true
        }
    }

    fun validateName(context: Context, name: String): Boolean {
        return when {
            name.isEmpty() -> {
                showError(context, "Naam is verplicht")
                false
            }
            name.length > 30 -> {
                showError(context, "Naam is te lang")
                false
            }
            else -> true
        }
    }

    fun validatePhone(context: Context, phone: String): Boolean {
        return when {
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
            else -> true
        }
    }

    fun validateEmail(context: Context, email: String): Boolean {
        return when {
            email.isEmpty() -> {
                showError(context, "E-mailadres is verplicht")
                false
            }
            email.length > 50 -> {
                showError(context, "E-mailadres is te lang")
                false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                showError(context, "Ongeldig e-mailadresformaat")
                false
            }
            else -> true
        }
    }

    fun validatePassword(context: Context, password: String, editMode: Boolean): Boolean {
        return when {
            (!editMode && password.isEmpty()) -> {
                showError(context, "Wachtwoord is verplicht")
                false
            }
            (password.isNotEmpty() && password.length < 6) -> {
                showError(context, "Wachtwoord moet minimaal 6 tekens lang zijn")
                false
            }
            else -> true
        }
    }

    fun validateWebsite(context: Context, website: String): Boolean {
        return when {
            !android.util.Patterns.WEB_URL.matcher(website).matches() -> {
                showError(context, "Ongeldig telefoonnummerformaat")
                false
            }
            else -> true
        }
    }

    fun validateAddress(context: Context, address: String): Boolean {
        return when {
            address.isEmpty() -> {
                showError(context, "Adres is verplicht")
                false
            }
            address.length > 50 -> {
                showError(context, "Adres is te lang")
                false
            }
            else -> true
        }
    }

    fun validateHouseNumber(context: Context, houseNumber: String): Boolean {
        return when {
            houseNumber.isEmpty() -> {
                showError(context, "Huisnummer is verplicht")
                false
            }
            houseNumber.length > 6 -> {
                showError(context, "Huisnummer is te lang")
                false
            }
            else -> true
        }
    }

    fun validatePostalCode(context: Context, postalCode: String): Boolean {
        return when {
            postalCode.isEmpty() -> {
                showError(context, "Postcode is verplicht")
                false
            }
            postalCode.length > 10 -> {
                showError(context, "Postcode is te lang")
                false
            }
            else -> true
        }
    }

    fun validatePlace(context: Context, place: String): Boolean {
        return when {
            place.isEmpty() -> {
                showError(context, "Plaats is verplicht")
                false
            }
            place.length > 30 -> {
                showError(context, "Plaats is te lang")
                false
            }
            else -> true
        }
    }

    fun validateCountry(context: Context, country: String): Boolean {
        return when {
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
            else -> true
        }
    }

    fun validateIban(context: Context, iban: String): Boolean {
        return when {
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
            else -> true
        }
    }

    fun validateBtw(context: Context, btw: String): Boolean {
        return when {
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
            else -> true
        }
    }

    fun validateKvK(context: Context, kvk: String): Boolean {
        return when {
            kvk.isEmpty() -> {
                showError(context, "KVK-nummer is verplicht")
                false
            }
            kvk.length > 15 -> {
                showError(context, "KVK-nummer is te lang")
                false
            }
            !kvk.all { it.isDigit() } -> {
                showError(context, "KVK-nummer mag alleen cijfers bevatten")
                false
            }
            else -> true
        }
    }

    private fun validateLogoUrl(context: Context, logoUrl: String): Boolean {
        return when {
            logoUrl.isEmpty() -> {
                showError(context, "Logo-URL is verplicht")
                false
            }
            logoUrl.length > 200 -> {
                showError(context, "Logo-URL is te lang")
                false
            }
            !android.util.Patterns.WEB_URL.matcher(logoUrl).matches() -> {
                showError(context, "Ongeldige URL")
                false
            }
            else -> true
        }
    }

    private fun validateProductName(context: Context, name: String): Boolean {
        return when {
            name.isBlank() -> {
                showError(context, "Productnaam is verplicht")
                false
            }
            name.length > 20 -> {
                showError(context, "Productnaam mag maximaal 20 tekens bevatten")
                false
            }
            else -> true
        }
    }

    private fun validateProductDescription(context: Context, description: String): Boolean {
        return when {
            description.length > 50 -> {
                showError(context, "Beschrijving mag maximaal 50 tekens bevatten")
                false
            }
            else -> true
        }
    }

    private fun validateProductPrice(context: Context, price: Double): Boolean {
        return when {
            price < 0 -> {
                showError(context, "Prijs mag niet negatief zijn")
                false
            }
            else -> true
        }
    }

    private fun validateProductTax(context: Context, tax: Double): Boolean {
        return when {
            tax < 0 -> {
                showError(context, "Belastingpercentage mag niet negatief zijn")
                false
            }
            else -> true
        }
    }

    private fun showError(context: Context, message: String) {
        val mainHandler = android.os.Handler(context.mainLooper)
        mainHandler.post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}