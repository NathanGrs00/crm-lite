package com.nmj_enterprise.crm_lite.controller

import android.content.Context
import android.util.Log
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.service.EmailSender
import com.nmj_enterprise.crm_lite.service.HTMLBuilder
import com.nmj_enterprise.crm_lite.service.PDFGenerator
import java.io.File

class PdfController {

    private val pdfGenerator = PDFGenerator()

    fun generateAndSendQuote(
        context: Context,
        customer: Customer,
        user: User,
        quote: Quote,
        productMap: Map<String, Product>
    ) {
        Log.d("PdfController", "Customer ID: ${customer.id}")
        // Roep de HTMLBuilder aan om de HTML-inhoud te genereren, stuur de benodigde gegevens mee
        val htmlContent = HTMLBuilder().buildQuoteHTML(
            customer = customer,
            user = user,
            quote = quote,
            productMap = productMap
        )

        // outputFilePath is het pad waar de PDF wordt opgeslagen
        // Dit is variabel gemaakt door de quote.id te gebruiken
        val outputFilePath = "/data/user/0/com.nmj_enterprise.crm_lite/cache/Quote_${quote.id}.pdf"

        // Roep de PDFGenerator aan om de PDF te genereren vanuit de HTML-inhoud
        pdfGenerator.generatePdfFromHtml(context, htmlContent, outputFilePath)

        val pdfFile = File(outputFilePath)
        val emailSender = EmailSender(context)
        emailSender.sendQuoteTo(
            customer = customer,
            user = user,
            pdfFile = pdfFile
        )
    }
}