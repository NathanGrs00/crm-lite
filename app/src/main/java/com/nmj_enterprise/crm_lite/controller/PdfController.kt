package com.nmj_enterprise.crm_lite.controller

import android.content.Context
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.service.EmailSender
import com.nmj_enterprise.crm_lite.service.HTMLBuilder
import com.nmj_enterprise.crm_lite.service.PDFGenerator
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils
import java.io.File

class PdfController {

    // Instantie van de PDFGenerator, om pdf bestanden te genereren.
    private val pdfGenerator = PDFGenerator()

    // Methode om de het pdf-bestand te genereren en te versturen.
    fun generateAndSendQuote(
        context: Context, // Context is nodig voor toegang tot resources.
        customer: Customer, // Klant is nodig voor klantgegevens zoals adres en naam.
        user: User, // Bedrijfsgegevens zijn nodig voor de offerte.
        quote: Quote, // Dit is een Offerte model met bijvoorbeeld datum, template en totaalbedrag.
        productMap: Map<String, Product> // Map met ID's en producten, voor meerdere producten.
    ) {
        // Roep de HTMLBuilder aan om de HTML-inhoud te genereren, stuur de benodigde gegevens mee
        val htmlContent = HTMLBuilder().buildQuoteHTML(
            customer = customer,
            user = user,
            quote = quote,
            productMap = productMap
        )

        // outputFilePath is het pad waar de PDF wordt opgeslagen, dit is lokaal in de cache,
        // omdat we geen toegang hebben tot Firebase Storage voor bestanden.
        // Dit is variabel gemaakt door de quote.id te gebruiken
        val outputFilePath = "/data/user/0/com.nmj_enterprise.crm_lite/cache/Quote_${quote.id}.pdf"

        // Roep de PDFGenerator aan om de PDF te genereren vanuit de HTML-inhoud
        // htmlContent is de template met ingevulde variabelen.
        // De outputFilePath is hierboven dynamisch gemaakt.
        pdfGenerator.generatePdfFromHtml(context, htmlContent, outputFilePath) { userAccepted ->
            // Deze callback wordt aangeroepen wanneer de gebruiker wil verzenden.
            if (userAccepted) {
                // En wordt hier gebruikt om er een File van te maken.
                // Dit is nodig om een bijlage te verzenden.
                val pdfFile = File(outputFilePath)
                // Roep in de EmailSender class, de sendQuoteTo methode aan om de mail te versturen.
                val emailSender = EmailSender(context)
                emailSender.sendQuoteTo(
                    customer = customer,
                    user = user,
                    pdfFile = pdfFile
                )
            } else {
                // Als de gebruiker de PDF niet accepteert, geef dan een melding weer.
                ToastMakerUtils.showShortToast(context, "Geen e-mail verstuurd.")
            }
        }
    }
}

