package com.nmj_enterprise.crm_lite.controller

import com.google.firebase.Timestamp
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.repository.QuoteRepository
import java.util.Calendar

class QuoteController {
    private val quoteRepository = QuoteRepository()

    fun getQuoteList(userId: String,
                     callback: (Result<List<Quote>>) -> Unit) {
        quoteRepository.getQuoteList(userId, callback)

    }

    fun getQuoteListByCustomerId(userId: String,
                                 customerId: String,
                                 callback: (Result<List<Quote>>) -> Unit) {
        quoteRepository.getQuoteListPerCustomer(userId, customerId, callback)
    }

    fun addQuote(
        userId: String,
        customerId: String,
        template: String,
        createdDate: Timestamp,
        productQuantities: Map<String, Int>,
        productPrices: Map<String, Double>, // Map of productId to unit price
        productTaxes: Map<String, Double>, // Map of productId to tax percentage
        callback: (Result<Quote>) -> Unit
    ) {
        val subtotal = productQuantities.entries.sumOf { (productId, quantity) ->
            quantity * (productPrices[productId] ?: 0.0)
        }
        val total = productQuantities.entries.sumOf { (productId, quantity) ->
            quantity * (productPrices[productId] ?: 0.0) * (1 + (productTaxes[productId] ?: 0.0) / 100)
        }

        val expirationDate = getExpirationDate(createdDate)

        val newQuote = Quote(
            id = "",
            userId = userId,
            customerId = customerId,
            template = template,
            createdDate = createdDate,
            expirationDate = expirationDate,
            productQuantities = productQuantities,
            subtotal = subtotal,
            total = total
        )
        try {
            return quoteRepository.addQuote(newQuote, callback)
        } catch (e: Exception) {
            callback(Result.failure(e))
        }
    }

    fun updateQuote(
        quoteId: String,
        userId: String,
        customerId: String,
        template: String,
        createdDate: Timestamp,
        productQuantities: Map<String, Int>,
        productPrices: Map<String, Double>,
        productTaxes: Map<String, Double>,
        callback: (Result<Boolean>) -> Unit
    ) {
        val subtotal = productQuantities.entries.sumOf { (productId, quantity) ->
            quantity * (productPrices[productId] ?: 0.0)
        }
        val total = productQuantities.entries.sumOf { (productId, quantity) ->
            quantity * (productPrices[productId] ?: 0.0) * (1 + (productTaxes[productId] ?: 0.0) / 100)
        }

        val expirationDate = getExpirationDate(createdDate)

        val updatedQuote = Quote(
            id = quoteId,
            userId = userId,
            customerId = customerId,
            template = template,
            createdDate = createdDate,
            expirationDate = expirationDate,
            productQuantities = productQuantities,
            subtotal = subtotal,
            total = total
        )
        return quoteRepository.updateQuote(updatedQuote, callback)
    }

    fun deleteQuote(quoteId: String, callback: (Result<Boolean>) -> Unit) {
        quoteRepository.deleteQuote(quoteId, callback)
    }

    fun getQuoteById(quoteId: String, callback: (Result<Quote>) -> Unit) {
        quoteRepository.getQuoteById(quoteId, callback)
    }

    fun getQuoteByName(quoteName: String, callback: (Result<Quote>) -> Unit) {
        quoteRepository.getQuoteByName(quoteName, callback)
    }

    fun validateQuote(
        customerId: String,
        template: String,
        productQuantities: Map<String, Int>,
        callback: (Boolean) -> Unit
    ) {
        if (customerId.isEmpty() || template.isEmpty()) {
            callback(false)
            return
        }
        if (productQuantities.isEmpty()) {
            callback(false)
            return
        }
        callback(true)
    }

    private fun getExpirationDate(createdDate: Timestamp) : Timestamp {
        val calendar = Calendar.getInstance()
        calendar.time = createdDate.toDate()
        calendar.add(Calendar.DAY_OF_MONTH, 30)
        return Timestamp(calendar.time)
    }
}