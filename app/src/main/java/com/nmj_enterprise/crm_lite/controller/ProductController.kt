package com.nmj_enterprise.crm_lite.controller

import com.nmj_enterprise.crm_lite.model.Product

class ProductController {
    // Functie om de lijst van producten van een klant op te halen.
    fun getProductList(userId: String): Result<List<Product>> {
        //TODO: remove comment when productRepository is implemented
        //return productRepository.getProductList(userId)
        return Result.success(emptyList()) // TODO: remove this line when productRepository is implemented
    }

    // Functie om een product toe te voegen aan de database.
    fun addProduct(userId: String,
                   name: String,
                   description: String,
                   price: Double,
                   tax: Double
    ): Result<Product> { // Return waarde is een Result object, dat kan aangeven of het succesvol is of niet.
        // Als de functie false teruggeeft, dan voldoet de input niet aan de norm.
        if (!validateProduct(name, description, price, tax)) {
            // Geeft een failure terug met een exception, dat de input niet geldig is.
            return Result.failure(Exception("Invalid product data"))
        }

        // Als de input geldig is, dan wordt er een nieuw product aangemaakt.
        val product = Product(
            id = "",
            userId = userId,
            name = name,
            description = description,
            price = price,
            tax = tax
        )
        // Hier wordt het product opgeslagen in de database.
        // TODO: remove comment when productRepository is implemented
        //return productRepository.createProduct(product)
        return Result.success(product) // TODO: remove this line when productRepository is implemented
    }

    // Functie om een product te updaten in de database.
    fun updateProduct(product: Product): Result<Boolean> {
        if (!validateProduct(product.name, product.description, product.price, product.tax)) {
            return Result.failure(Exception("Invalid product data"))
        }
        // TODO: remove comment when productRepository is implemented
        //return productRepository.updateProduct(product)
        return Result.success(true) // TODO: remove this line when productRepository is implemented
    }

    // Functie om een product te verwijderen uit de database.
    fun deleteProduct(productId: String): Result<Boolean> {
        // TODO: remove comment when productRepository is implemented
        // return productRepository.deleteProduct(productId)
        return Result.success(true) // TODO: remove this line when productRepository is implemented
    }

    // Functie om een product op te halen uit de database, met id.
    fun getProductById(productId: String): Result<Product?> {
        // TODO: remove comment when productRepository is implemented
        //return productRepository.getProductById(productId)
        return Result.success(null) // TODO: remove this line when productRepository is implemented
    }

    // Functie om een product op te halen uit de database, met naam. (voor de zoekfunctie)
    fun getProductByName(name: String): Result<Product?> {
        // TODO: remove comment when productRepository is implemented
        //return productRepository.getProductByName(name)
        return Result.success(null) // TODO: remove this line when productRepository is implemented
    }

    // Functie om de invoergegevens te valideren.
    fun validateProduct(name: String,
                        description: String,
                        price: Double,
                        tax: Double
    ): Boolean {
        // Geef true als de volgende voorwaarden waar zijn:
        return name.isNotBlank() &&
                name.length >= 20 &&
                price >=0 &&
                tax >= 0 &&
                description.length <= 50
    }
}