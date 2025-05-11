package com.nmj_enterprise.crm_lite.utils

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.nmj_enterprise.crm_lite.model.Product
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalculationsUtilsTest {

    private lateinit var context: Context
    private lateinit var productMap: Map<String, Product>
    private lateinit var productQuantities: Map<String, Int>

    @Before
    fun setup() {
        context = InstrumentationRegistry.getInstrumentation().targetContext

        productMap = mapOf(
            "p1" to Product("1", "1", "Widget", "Test product", 10.0, 21.0),
            "p2" to Product("2","1","Gadget", "Another product", 20.0, 9.0)
        )

        productQuantities = mapOf(
            "p1" to 2,
            "p2" to 1
        )
    }

    @Test fun calculateSubtotal_correctResult() {
        val result = CalculationsUtils.calculateSubtotal(productQuantities, productMap)
        assertEquals(40.0, result, 0.001) // (2×10) + (1×20)
    }

    @Test fun calculateTotalTax_correctResult() {
        val result = CalculationsUtils.calculateTotalTax(productQuantities, productMap)
        assertEquals(6.0, result, 0.001) // 2×10×0.21 + 1×20×0.09 = 4.2 + 1.8
    }

    @Test fun calculateTotal_correctResult() {
        val result = CalculationsUtils.calculateTotal(productQuantities, productMap)
        assertEquals(46.0, result, 0.001) // 40.0 + 6.0
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculateSubtotal_missingProduct_throws() {
        val invalid = mapOf("invalid_id" to 1)
        CalculationsUtils.calculateSubtotal(invalid, productMap)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculateTotalTax_missingProduct_throws() {
        val invalid = mapOf("invalid_id" to 1)
        CalculationsUtils.calculateTotalTax(invalid, productMap)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculateTotal_missingProduct_throws() {
        val invalid = mapOf("invalid_id" to 1)
        CalculationsUtils.calculateTotal(invalid, productMap)
    }
}
