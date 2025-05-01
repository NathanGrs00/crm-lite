package com.nmj_enterprise.crm_lite.controller

import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.repository.CustomerRepository


class CustomerController {

    // Hier wordt de repository aangemaakt, die de database aanroept.
    private val customerRepository = CustomerRepository()

    // Functie om de lijst van klanten van een gebruiker op te halen.
    fun getCustomerList(userId: String, callback: (Result<List<Customer>>) -> Unit) {
        customerRepository.getCustomerList(userId, callback)
    }

    // Functie om een klant toe te voegen aan de database.
    fun addCustomer(
        userId: String,
        fullName: String,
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
        logoUrl: String,
        callback: (Result<Boolean>) -> Unit
    ) { // Return waarde is een Result object, dat kan aangeven of het succesvol is of niet.

        // Als de functie false teruggeeft, dan voldoet de input niet aan de norm.
        if (!validateCustomer(
                fullName,
                email,
                phone,
                street,
                houseNumber,
                place,
                postalCode,
                country,
                kvkNumber,
                paymentMethod,
                notes,
                logoUrl)
            ) {
                // Geeft een failure terug met een exception, dat de input niet geldig is.
                callback(Result.failure(Exception("Verkeerde invoer")))
                return
        }

        // Als de input geldig is, dan wordt er een nieuwe klant aangemaakt.
        val customer = Customer(
            id = "",
            userId = userId,
            fullName = fullName,
            email = email,
            phone = phone,
            street = street,
            houseNumber = houseNumber,
            place = place,
            postalCode = postalCode,
            country = country,
            kvkNumber = kvkNumber,
            paymentMethod = paymentMethod,
            notes = notes,
            logoUrl = logoUrl
        )

        // Hier wordt de klant opgeslagen in de database.
        customerRepository.addCustomer(customer, callback)
    }

    // Functie om een klant te updaten in de database.
    fun updateCustomer(customer: Customer, callback: (Result<Boolean>) -> Unit) {
        if (!validateCustomer(customer.fullName,
                customer.email,
                customer.phone,
                customer.street,
                customer.houseNumber,
                customer.place,
                customer.postalCode,
                customer.country,
                customer.kvkNumber,
                customer.paymentMethod,
                customer.notes,
                customer.logoUrl)) {
            callback(Result.failure(Exception("Verkeerde invoer")))
            return
        }
        customerRepository.updateCustomer(customer, callback)
    }

    // Functie om een klant te verwijderen uit de database.
    fun deleteCustomer(customerId: String, callback: (Result<Boolean>) -> Unit){
        customerRepository.deleteCustomer(customerId, callback)
    }

    // Functie om een klant op te halen uit de database, met id.
    fun getCustomerById(customerId: String, callback: (Result<Customer?>) -> Unit){
        customerRepository.getCustomerById(customerId, callback)
    }

    // Functie om een klant op te halen uit de database, met naam. (voor de zoekfunctie)
    fun getCustomerByName(fullName: String, userId: String, callback: (Result<List<Customer?>>) -> Unit) {
        customerRepository.getCustomerByName(fullName, userId, callback)
    }

    // Functie om de invoergegevens te valideren.
    fun validateCustomer(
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
        // Geef true als de volgende voorwaarden waar zijn:
        //TODO: Maak hier een betere validatie van, in plaats van alles onder elkaar.
        return name.isNotBlank() &&
                name.length <= 30 &&
                email.isNotBlank() &&
                email.length <= 50 &&
                email.matches(Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) && // E-mail moet een geldig e-mailadres zijn.
                phone.matches(Regex("^[0-9]{10,15}$")) && // Telefoonnummer moet tussen de 10 en 15 cijfers zijn.
                street.isNotBlank() &&
                street.length <= 50 &&
                houseNumber.isNotBlank() &&
                houseNumber.length <= 5 && // Huisnummer moet maximaal 10 tekens zijn.
                houseNumber.matches(Regex("^[0-9]+$")) && // Huisnummer moet een getal zijn.
                place.isNotBlank() &&
                place.length <= 50 &&
                postalCode.isNotBlank() &&
                postalCode.length <= 7 && // Postcode moet maximaal 7 tekens zijn.
                postalCode.matches(Regex("^[0-9]{4} ?[A-Z]{2}$")) && // Postcode moet een geldig Nederlands postcode zijn.
                country.isNotBlank() &&
                country.length <= 50 &&
                ((kvkNumber.isNullOrBlank()) || (kvkNumber.matches(Regex("^[0-9]{8}$")))) &&// KVK-nummer moet een geldig Nederlands KVK-nummer zijn.
                paymentMethod.isNotBlank() &&
                notes.length <= 400 // Notities moeten maximaal 400 tekens zijn.
    }
}