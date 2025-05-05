package com.nmj_enterprise.crm_lite.utils

object CalculationsUtils {
    fun calculateSubtotal(
        productQuantities: Map<String, Int>,
        productPrices: Map<String, Double>
    ): Double {
        return productQuantities.entries.sumOf { (productId, quantity) ->
            quantity * (productPrices[productId] ?: 0.0)
        }
    }

    fun calculateTotalTax(
        productQuantities: Map<String, Int>,
        productPrices: Map<String, Double>,
        productTaxes: Map<String, Double>
    ): Double {
        return productQuantities.entries.sumOf { (productId, quantity) ->
            val unitPrice = productPrices[productId] ?: 0.0
            val taxPercent = productTaxes[productId] ?: 0.0
            quantity * unitPrice * taxPercent / 100
        }
    }

    fun calculateTotal(
        productQuantities: Map<String, Int>,
        productPrices: Map<String, Double>,
        productTaxes: Map<String, Double>
    ): Double {
        val subtotal = calculateSubtotal(productQuantities, productPrices)
        val totalTax = calculateTotalTax(productQuantities, productPrices, productTaxes)
        return subtotal + totalTax
    }
}