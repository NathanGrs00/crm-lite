package com.nmj_enterprise.crm_lite.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nmj_enterprise.crm_lite.model.Product



class ProductRepository {
    // Referentie naar de Firestore database instance
    private val fbDatabase = Firebase.firestore

    // Haal de lijst van producten op uit de database
    fun getProductList(userId: String, callback: (Result<List<Product>>) -> Unit) {
        // Haal de producten op uit de database waar de userId overeenkomt
        fbDatabase.collection("product")
            // Vergelijkt de userId met de userId in de database
            .whereEqualTo("userId", userId)
            // Haal de producten op
            .get()
            // Als het ophalen van de producten is gelukt
            .addOnSuccessListener { result ->
                // Maakt een lijst aan en vult deze met de producten
                val productList = result.map { document ->
                    val product = document.toObject(Product::class.java)
                    product.id = document.id
                    product
                }
                callback(Result.success(productList))
            }
            // Als het ophalen van de producten is mislukt
            .addOnFailureListener { exception ->
                // Geef een foutmelding weer
                callback(Result.failure(exception))
            }
    }

    // Voeg een nieuw product toe aan de database
    fun addProduct(newProduct: Product, callback: (Result<Product>) -> Unit) {
        // Voeg een nieuw product toe aan de database
        fbDatabase.collection("product")
            .add(newProduct)
            // Als het toevoegen van het product is gelukt
            .addOnSuccessListener { result ->
                // Geeft het nieuwe product terug
                newProduct.id = result.id
                callback(Result.success(newProduct))
            }
            // Als het toevoegen van het product is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    // Update een bestaand product in de database
    fun updateProduct(product: Product, callback: (Result<Boolean>) -> Unit) {
        // Update een bestaand product in de database
        fbDatabase.collection("product").document(product.id)
            .set(product)
            // Als het updaten van het product is gelukt
            .addOnSuccessListener {
                // Geeft true terug als het updaten is gelukt
                callback(Result.success(true))
            }
            // Als het updaten van het product is mislukt
            .addOnFailureListener { exception ->
                // Geeft false terug als het updaten is mislukt
                callback(Result.failure(exception))
            }
    }

    // Verwijder een product uit de database
    fun deleteProduct(productId: String, callback: (Result<Boolean>) -> Unit) {
        // Verwijder een product uit de database
        fbDatabase.collection("product").document(productId)
            .delete()
            // Als het verwijderen van het product is gelukt
            .addOnSuccessListener {
                // Geeft true terug als het verwijderen is gelukt
                callback(Result.success(true))
            }
            // Als het verwijderen van het product is mislukt
            .addOnFailureListener { exception ->
                // Geeft false terug als het verwijderen is mislukt
                callback(Result.failure(exception))
            }
    }

    // Haal een product op uit de database op basis van het ID
    fun getProductById(productId: String, callback: (Result<Product>) -> Unit) {
        // Haal eerst alle producten op uit de database
        fbDatabase.collection("product")
            .document(productId)
            .get()
            // Als het ophalen van het product is gelukt
            .addOnSuccessListener { result ->
                if (result.exists()) {
                   val product = result.toObject(Product::class.java)
                    if (product != null) {
                        callback(Result.success(product))
                    } else {
                        callback(Result.failure(Exception("Failed to convert document to Product")))
                    }
                } else {
                    callback(Result.failure(Exception("Product not found")))
                }
            }
            .addOnFailureListener { exception ->
                // Als het ophalen van de producten is mislukt, geef een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    // Haal een product op uit de database op basis van de naam
    fun getProductByName(productName: String, userId: String, callback: (Result<List<Product>>) -> Unit) {
        // Haal eerst alle producten op uit de database
        fbDatabase.collection("product")
            .whereEqualTo("userId", userId)
            .whereEqualTo("name", productName)
            .get()
            // Als het ophalen van de producten is gelukt
            .addOnSuccessListener { result ->
                // Maak een lijst aan om de producten op te slaan
                val productList = result.map { it.toObject(Product::class.java) }

                // Als het product is gevonden, geef het terug via de callback
                if (productList.isNotEmpty()) {
                    callback(Result.success(productList))
                } else {
                    // Als het product niet is gevonden, geef een foutmelding terug
                    callback(Result.failure(Exception("Product not found")))
                }
            }.addOnFailureListener { exception ->
                // Als het ophalen van de producten is mislukt, geef een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    fun getProductsByIds(productIds: Set<String>, callback: (Result<List<Product>>) -> Unit) {
        if (productIds.isEmpty()) {
            callback(Result.success(emptyList()))
            return
        }

        fbDatabase.collection("product")
            .get()
            .addOnSuccessListener { result ->
                val products = result.mapNotNull { document ->
                    if (productIds.contains(document.id)) {
                        val product = document.toObject(Product::class.java)
                        product.id = document.id
                        product
                    } else {
                        null
                    }
                }
                callback(Result.success(products))
            }
            .addOnFailureListener { exception ->
                callback(Result.failure(exception))
            }
    }
}