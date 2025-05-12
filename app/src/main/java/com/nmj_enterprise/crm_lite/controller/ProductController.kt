package com.nmj_enterprise.crm_lite.controller

import android.content.Context
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.repository.ProductRepository
import com.nmj_enterprise.crm_lite.utils.ValidationUtils

class ProductController(private val context: Context) {
    private val productRepository = ProductRepository()

    // Functie om de lijst van producten van een klant op te halen.
    fun getProductList(userId: String, callback: (Result<List<Product>>) -> Unit) {
        productRepository.getProductList(userId) { result ->
            callback(result)
        }
    }

    // Functie om een product toe te voegen aan de database.
    fun addProduct(userId: String,
                   name: String,
                   description: String,
                   price: Double,
                   tax: Double,
                   callback: (Result<Product>) -> Unit
    ) { // Return waarde is een Result object, dat kan aangeven of het succesvol is of niet.
        // Als validateProduct false teruggeeft, dan voldoet de input niet aan de norm.
        if (!ValidationUtils.validateProduct(context, name, description, price, tax)) {
            // Geeft een failure terug met een exception, dat de input niet geldig is.
            callback(Result.failure(Exception("Verkeerde productgegevens")))
            return
        }

        // Als de input geldig is, dan wordt er een nieuw product aangemaakt.
        val product = Product(
            id = "", // Dit wordt later door de database gegenereerd.
            userId = userId,
            name = name,
            description = description,
            price = price,
            taxPercent = tax
        )
        // Hier wordt het product opgeslagen in de database.
        productRepository.addProduct(product) { result ->
            // Callback met het resultaat van de database operatie.
            callback(result)
        }
    }

    // Functie om een product te updaten in de database.
    fun updateProduct(product: Product, callback: (Result<Boolean>) -> Unit) {
        // Controleer eerst of de invoer geldig is.
        if (!ValidationUtils.validateProduct(
                context,
                product.name,
                product.description,
                product.price,
                product.taxPercent)) {
            // Als de invoer niet geldig is, geef een failure terug met een exception.
            callback(Result.failure(Exception("Verkeerde productgegevens")))
            // Stop met uitvoeren van de functie.
            return
        }
        // Als de invoer geldig is, update het product in de database.
        productRepository.updateProduct(product) { result ->
            // Callback met het resultaat van de database operatie.
            callback(result)
        }
    }

    // Functie om een product te verwijderen uit de database.
    fun deleteProduct(productId: String, callback: (Result<Boolean>) -> Unit){
        // Roep de deleteProduct functie aan van de repository.
        productRepository.deleteProduct(productId) { result ->
            callback(result)
        }
    }

    // Functie om een product op te halen uit de database, met id.
    fun getProductById(productId: String, callback: (Result<Product>) -> Unit) {
        // Roep de getProductById functie aan van de repository.
        return productRepository.getProductById(productId) { result ->
            callback(result)
        }
    }

    // Functie die nodig is om producten op te halen met een set van productId's.
    // Dit is nodig voor het heropenen van offertes, nadat ze zijn aangemaakt.
    fun getProductsByIds(productIds: Set<String>, callback: (Result<List<Product>>) -> Unit) {
        // Roep de getProductsByIds functie aan van de repository.
        productRepository.getProductsByIds(productIds) { result ->
            callback(result)
        }
    }
}