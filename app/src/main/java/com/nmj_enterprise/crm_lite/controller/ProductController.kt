package com.nmj_enterprise.crm_lite.controller

import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.repository.ProductRepository

class ProductController {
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
        // Als de functie false teruggeeft, dan voldoet de input niet aan de norm.
        if (!validateProduct(name, description, price, tax)) {
            // Geeft een failure terug met een exception, dat de input niet geldig is.
            callback(Result.failure(Exception("Verkeerde productgegevens")))
            return
        }

        // Als de input geldig is, dan wordt er een nieuw product aangemaakt.
        val product = Product(
            id = "",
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
        if (!validateProduct(product.name, product.description, product.price, product.taxPercent)) {
            callback(Result.failure(Exception("Verkeerde productgegevens")))
            return
        }
        productRepository.updateProduct(product) { result ->
            callback(result)
        }
    }

    // Functie om een product te verwijderen uit de database.
    fun deleteProduct(productId: String, callback: (Result<Boolean>) -> Unit){
        productRepository.deleteProduct(productId) { result ->
            callback(result)
        }
    }

    // Functie om een product op te halen uit de database, met id.
    fun getProductById(productId: String, callback: (Result<Product>) -> Unit) {
        return productRepository.getProductById(productId) { result ->
            callback(result)
        }
    }

    // Functie om een product op te halen uit de database, met naam. (voor de zoekfunctie)
    fun getProductByName(name: String, userId: String, callback: (Result<List<Product>>) -> Unit) {
        productRepository.getProductByName(name, userId) { result ->
            callback(result)
        }
    }

    // Functie om de invoergegevens te valideren.
    private fun validateProduct(name: String,
                        description: String,
                        price: Double,
                        tax: Double
    ): Boolean {
        // Geef true als de volgende voorwaarden waar zijn:
        return name.isNotBlank() &&
                name.length <= 20 &&
                price >= 0 &&
                tax >= 0 &&
                description.length <= 50
    }

    fun getProductsByIds(productIds: Set<String>, callback: (Result<List<Product>>) -> Unit) {
        productRepository.getProductsByIds(productIds) { result ->
            callback(result)
        }
    }
}