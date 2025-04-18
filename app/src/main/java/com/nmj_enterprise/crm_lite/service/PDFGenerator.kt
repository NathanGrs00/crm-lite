package com.nmj_enterprise.crm_lite.service

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.os.Looper
import android.print.PrintAttributes
import android.print.pdf.PrintedPdfDocument
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.File
import java.io.FileOutputStream

class PDFGenerator {
    // Methode om een PDF te genereren vanuit een HTML-sjabloon
    fun generatePDF(
        // Geef de context, HTML-sjabloon en bestandsnaam door
        context: Context,
        htmlTemplate: String,
        fileName: String,
        // Callback voor wanneer de PDF-generatie is voltooid
        onComplete: (pdfFile: File?) -> Unit
    ) {
        // Zorg ervoor dat de code op de hoofdthread wordt uitgevoerd, dit is nodig om de WebView te gebruiken
        android.os.Handler(Looper.getMainLooper()).post {
            // Maakt een WebView aan
            val webView = WebView(context)
            // Laad de HTML in de WebView, met de juiste MIME-type en encoding
            webView.loadDataWithBaseURL(null, htmlTemplate, "text/html", "UTF-8", null)

            // Stel een WebViewClient in om de PDF-generatie te beheren
            webView.webViewClient = object : WebViewClient() {
                // Deze methode wordt aangeroepen wanneer de pagina is geladen, view is de WebView en url is de URL van de geladen pagina
                override fun onPageFinished(view: WebView?, url: String?) {
                    // Maak een nieuwe PdfDocument aan met de juiste afmetingen en resolutie
                    val document = PrintedPdfDocument(
                        context,
                        PrintAttributes.Builder()
                            // Stel de afmetingen in op A4-formaat
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            // Stel de resolutie in op 300 dpi
                            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                            // Stel de marges in op geen marges
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            // Bouw de PrintAttributes op
                            .build()
                    )

                    // Maak een PdfDocument.PageInfo aan met de juiste afmetingen en pagina-nummer
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                    // Maak een nieuwe pagina aan in het PdfDocument
                    val page = document.startPage(pageInfo)

                    // Teken de WebView op de pagina
                    webView.draw(page.canvas)
                    // Sluit de pagina af
                    document.finishPage(page)

                    // Maak een bestand aan in de cache-directory van de app met de opgegeven bestandsnaam
                    val filePath = File(context.cacheDir, "$fileName.pdf")
                    // Maak een nieuwe FileOutputStream aan om de PDF naar het bestand te schrijven
                    document.writeTo(FileOutputStream(filePath))
                    // Sluit het PdfDocument af
                    document.close()

                    // Oncomplete callback aanroepen met het bestandspad van de PDF
                    onComplete(filePath)
                }
            }
        }
    }
}