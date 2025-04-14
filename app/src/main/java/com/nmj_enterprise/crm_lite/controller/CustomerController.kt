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
            return Result.failure(Exception("Invalid customer data"))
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
            return Result.failure(Exception("Invalid customer data"))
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
        return Result.success(null) // TODO: Haal deze regel weg als customerRepository is geïmplementeerd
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
                kvkNumber.isNullOrBlank() || kvkNumber!!.matches(Regex("^[0-9]{8}$")) && // KVK-nummer moet een geldig Nederlands KVK-nummer zijn.
                paymentMethod.isNotBlank() &&
                notes.length <= 400 && // Notities moeten maximaal 400 tekens zijn.
                logoUrl.isNotBlank() &&
                logoUrl.length <= 200 && // URL moet maximaal 200 tekens zijn.
                logoUrl.matches(Regex("^(http|https)://.*\\.(jpg|jpeg|png|gif)$")) // URL moet een geldig afbeeldingsformaat zijn.
    }
}