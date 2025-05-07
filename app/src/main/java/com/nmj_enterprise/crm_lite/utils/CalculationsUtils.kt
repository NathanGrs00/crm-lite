package com.nmj_enterprise.crm_lite.utils

import com.nmj_enterprise.crm_lite.model.Product

object CalculationsUtils {
    fun calculateSubtotal(
        productQuantities: Map<Product, Int>
    ): Double {
        return productQuantities.entries.sumOf { (product, quantity) ->
            quantity * product.price
        }
    }

    fun calculateTotalTax(
        productQuantities: Map<Product, Int>,
    ): Double {
        return productQuantities.entries.sumOf { (product, quantity) ->
            val unitPrice = product.price
            val taxPercent = product.taxPercent
            quantity * unitPrice * taxPercent / 100
        }
    }

    fun calculateTotal(
        productQuantities: Map<Product, Int>,
    ): Double {
        val subtotal = calculateSubtotal(productQuantities)
        val totalTax = calculateTotalTax(productQuantities)
        return subtotal + totalTax
    }
}