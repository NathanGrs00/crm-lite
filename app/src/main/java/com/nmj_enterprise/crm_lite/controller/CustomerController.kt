package com.nmj_enterprise.crm_lite.controller

import android.content.Context
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.repository.CustomerRepository
import com.nmj_enterprise.crm_lite.utils.ValidationUtils


class CustomerController(private val context: Context) {

    // Hier wordt de repository aangemaakt, die de databasehandelingen verricht.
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

        // Als de functie validateCustomer false teruggeeft, dan voldoet de input niet aan de norm.
        if (!ValidationUtils.validateCustomer(
                context,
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
            id = "", // ID is leeg, want dit wordt door Firebase gegenereert.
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
        // Controleer de invoer met de methode.
        if (!ValidationUtils.validateCustomer(
                context,
                customer.fullName,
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
            // Geef een failure terug als de waardes verkeerd zijn.
            callback(Result.failure(Exception("Verkeerde invoer")))
            return
        }
        // Als validateCustomer wel klopt, roep de update methode aan in the Repository.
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
}