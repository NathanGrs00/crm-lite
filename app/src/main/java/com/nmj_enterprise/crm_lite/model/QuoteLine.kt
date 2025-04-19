package com.nmj_enterprise.crm_lite.model

class QuoteLine(
    val productId: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val taxPercent: Double = 0.0
)