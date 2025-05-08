package com.nmj_enterprise.crm_lite.utils

import com.nmj_enterprise.crm_lite.model.Product

object CalculationsUtils {
    fun calculateSubtotal(
        productQuantities: Map<String, Int>,
        productMap: Map<String, Product>
    ): Double {
        return productQuantities.entries.sumOf { (productId, quantity) ->
            val product = productMap[productId] ?: throw IllegalArgumentException ("Product niet gevonden")
            quantity * product.price
        }
    }

    fun calculateTotalTax(
        productQuantities: Map<String, Int>,
        productMap: Map<String, Product>
    ): Double {
        return productQuantities.entries.sumOf { (productId, quantity) ->
            val product = productMap[productId] ?: throw IllegalArgumentException ("Product niet gevonden")
            val unitPrice = product.price
            val taxPercent = product.taxPercent
            quantity * unitPrice * taxPercent / 100
        }
    }

    fun calculateTotal(
        productQuantities: Map<String, Int>,
        productMap : Map<String, Product>
    ): Double {
        val subtotal = calculateSubtotal(productQuantities, productMap)
        val totalTax = calculateTotalTax(productQuantities, productMap)
        return subtotal + totalTax
    }
}