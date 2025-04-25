package com.nmj_enterprise.crm_lite.controller

import com.google.firebase.Timestamp
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.model.QuoteLine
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

    fun addQuote(userId: String,
                 customerId: String,
                 template: String,
                 createdDate: Timestamp,
                 productsList: List<QuoteLine>,
                 callback: (Result<Boolean>) -> Unit) {

        val subtotal = productsList.sumOf { product ->
            product.quantity * product.unitPrice
        }
        val total = productsList.sumOf { product ->
            product.quantity * product.unitPrice * (product.taxPercent / 100)
        }

        val expirationDate = getExpirationDate(createdDate)

        val newQuote = Quote(
            id = "",
            userId = userId,
            customerId = customerId,
            template = template,
            createdDate = createdDate,
            expirationDate = expirationDate,
            lineItems = productsList,
            subtotal = subtotal,
            total = total
        )
        try {
            return quoteRepository.addQuote(newQuote, callback)
        } catch (e: Exception) {
            callback(Result.failure(e))
        }
    }

    fun updateQuote(quoteId: String,
                    userId: String,
                    customerId: String,
                    template: String,
                    createdDate: Timestamp,
                    productsList: List<QuoteLine>,
                    callback: (Result<Boolean>) -> Unit) {

        val subtotal = productsList.sumOf { product ->
            product.quantity * product.unitPrice
        }
        val total = productsList.sumOf { product ->
            product.quantity * product.unitPrice * (product.taxPercent / 100)
        }

        val expirationDate = getExpirationDate(createdDate)

        val updatedQuote = Quote(
            id = quoteId,
            userId = userId,
            customerId = customerId,
            template = template,
            createdDate = createdDate,
            expirationDate = expirationDate,
            lineItems = productsList,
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

    fun validateQuote(customerId: String,
                     template: String,
                     productsList: List<QuoteLine>,
                     callback: (Boolean) -> Unit) {
        // Hier kan je de validatie logica toevoegen
        // Bijvoorbeeld controleren of de klantId en template niet leeg zijn
        if (customerId.isEmpty() || template.isEmpty()) {
            callback(false)
            return
        }
        // Controleer of de productenlijst niet leeg is
        if (productsList.isEmpty()) {
            callback(false)
            return
        }
        // Als alles geldig is, geef true terug
        callback(true)
    }

    private fun getExpirationDate(createdDate: Timestamp) : Timestamp {
        val calendar = Calendar.getInstance()
        calendar.time = createdDate.toDate()
        calendar.add(Calendar.DAY_OF_MONTH, 30)
        return Timestamp(calendar.time)
    }
}