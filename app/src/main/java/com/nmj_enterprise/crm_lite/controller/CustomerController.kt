package com.nmj_enterprise.crm_lite.controller

import com.nmj_enterprise.crm_lite.model.Customer


class CustomerController {

    // Functie om de lijst van klanten van een gebruiker op te halen.
    fun getCustomerList(userId: String): Result<List<Customer>> {
        //TODO: Haal commentaar weg als customerRepository is geïmplementeerd
        //return customerRepository.getCustomerList(userId)
        return Result.success(emptyList()) // TODO: Haal deze regel weg als customerRepository is geïmplementeerd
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
        logoUrl: String
    ): Result<Customer> { // Return waarde is een Result object, dat kan aangeven of het succesvol is of niet.

        // Als de functie false teruggeeft, dan voldoet de input niet aan de norm.
        if (!validateCustomer(fullName,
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
                logoUrl)) {

            // Geeft een failure terug met een exception, dat de input niet geldig is.
            return Result.failure(Exception("Verkeerde invoer"))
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
        // TODO: Haal commentaar weg als customerRepository is geïmplementeerd
        //return customerRepository.createCustomer(customer)
        return Result.success(customer) // TODO: Haal deze regel weg als customerRepository is geïmplementeerd
    }

    // Functie om een klant te updaten in de database.
    fun updateCustomer(customer: Customer): Result<Boolean> {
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
            return Result.failure(Exception("Verkeerde invoer"))
        }

        // TODO: Haal commentaar weg als customerRepository is geïmplementeerd
        //return customerRepository.updateCustomer(customer)
        return Result.success(true) // TODO: Haal deze regel weg als customerRepository is geïmplementeerd
    }

    // Functie om een klant te verwijderen uit de database.
    fun deleteCustomer(customerId: String): Result<Boolean> {
        // TODO: Haal commentaar weg als customerRepository is geïmplementeerd
        // return customerRepository.deleteCustomer(customerId)
        return Result.success(true) // TODO: Haal deze regel weg als customerRepository is geïmplementeerd
    }

    // Functie om een klant op te halen uit de database, met id.
    fun getCustomerById(customerId: String): Result<Customer?> {
        // TODO: Haal commentaar weg als customerRepository is geïmplementeerd
        //return customerRepository.getCustomerById(customerId)
        val mockCustomer = Customer(
            id = "1",
            userId = "123",
            fullName = "John Doe",
            email = "johndoe@example.com",
            phone = "1234567890",
            street = "Main Street",
            houseNumber = "42",
            place = "Springfield",
            postalCode = "1234 AB",
            country = "Netherlands",
            kvkNumber = "12345678",
            paymentMethod = "iDeal",
            notes = "This is a test customer.",
            logoUrl = "data:image/jpeg;base64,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")
        return Result.success(mockCustomer) // TODO: Haal deze regel weg als customerRepository is geïmplementeerd
    }

    // Functie om een klant op te halen uit de database, met naam. (voor de zoekfunctie)
    fun getCustomerByName(fullName: String): Result<Customer?> {
        // TODO: Haal commentaar weg als customerRepository is geïmplementeerd
        //return customerRepository.getCustomerByName(fullName)
        return Result.success(null) // TODO: Haal deze regel weg als customerRepository is geïmplementeerd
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