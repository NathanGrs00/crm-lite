package com.nmj_enterprise.crm_lite.controller

import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.repository.QuoteRepository

class QuoteController {
    private val quoteRepository = QuoteRepository()

    fun getQuoteList(userId: String, callback: (Result<List<Quote>>) -> Unit) {
        quoteRepository.getQuoteList(userId, callback)
    }

    fun getQuoteListByCustomerId(userId: String, customerId: String, callback: (Result<List<Quote>>) -> Unit) {
        quoteRepository.getQuoteListPerCustomer(userId, customerId, callback)
    }

    fun addQuote(newQuote: Quote, callback: (Result<Quote>) -> Unit) {
        quoteRepository.addQuote(newQuote, callback)
    }

    fun updateQuote(quote: Quote, callback: (Result<Boolean>) -> Unit) {
        quoteRepository.updateQuote(quote, callback)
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
}