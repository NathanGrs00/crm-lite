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
                    // Zet het document om naar een Product object
                    val product = document.toObject(Product::class.java)
                    // Voeg het document ID toe aan het product object,
                    // zodat we het product later kunnen bewerken of verwijderen
                    product.id = document.id
                    // Geeft het product object terug
                    product
                }
                // Geef de lijst van producten terug via de callback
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
                // Voeg het document ID toe aan het product object,
                // zodat we het product later kunnen bewerken of verwijderen
                newProduct.id = result.id
                // Geeft het nieuwe product terug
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
        fbDatabase.collection("product")
            // Specificeer het document dat geupdate moet worden
            .document(product.id)
            // update het product met het nieuwe product object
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
        fbDatabase.collection("product")
            // Specificeer het document dat verwijderd moet worden
            .document(productId)
            // Verwijder het product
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
            // Specificeer het document dat opgehaald moet worden
            .document(productId)
            // Haal het product op
            .get()
            // Als het ophalen van het product is gelukt
            .addOnSuccessListener { result ->
                // Zet het document om naar een Product object
                val product = result.toObject(Product::class.java)
                // Als het product is aangemaakt en het document bestaat,
                if (result.exists() && product != null) {
                    // Geeft het product terug via de callback
                    callback(Result.success(product))
                } else {
                    // Geef een foutmelding terug als het product niet is aangemaakt
                    callback(Result.failure(Exception("Failed to convert document to Product")))
                }
            }
            // Als het ophalen van het product is mislukt
            .addOnFailureListener { exception ->
                // Geeft een foutmelding terug
                callback(Result.failure(exception))
            }
    }

    // Haalt een lijst van producten op, op basis van een set van product IDs
    // Een set, omdat we geen dubbele product IDs willen
    fun getProductsByIds(productIds: Set<String>, callback: (Result<List<Product>>) -> Unit) {
        // Als de set van product IDs leeg is, geef een lege lijst terug
        if (productIds.isEmpty()) {
            callback(Result.success(emptyList()))
            return
        }

        // Haal de producten op uit de database
        fbDatabase.collection("product")
            .get()
            // Als het ophalen van de producten is gelukt
            .addOnSuccessListener { result ->
                // Maak een lijst aan en vul deze met de producten
                val products = result.mapNotNull { document ->
                    // Als de product ID in de set van product IDs zit,
                    if (productIds.contains(document.id)) {
                        // Zet het document om naar een Product object
                        val product = document.toObject(Product::class.java)
                        // Voeg het document ID toe aan het product object,
                        // zodat we het product later kunnen bewerken of verwijderen
                        product.id = document.id
                        // Geef het product object terug
                        product
                    } else {
                        // Als de product ID niet in de set van product IDs zit, geef null terug
                        null
                    }
                }
                // Geef de lijst van producten terug via de callback
                callback(Result.success(products))
            }
            // Als het ophalen van de producten is mislukt
            .addOnFailureListener { exception ->
                // Geef een foutmelding weer
                callback(Result.failure(exception))
            }
    }
}