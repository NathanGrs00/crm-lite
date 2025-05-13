package com.nmj_enterprise.crm_lite.service

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AlertDialog

class PDFGenerator {
    // Methode om een PDF te genereren vanuit een HTML-sjabloon
    fun generatePdfFromHtml(context: Context, html: String, fileName: String, onDialogResult: (Boolean) -> Unit) {
        // Maak een WebView aan om de HTML-inhoud te laden
        val webView = WebView(context)
        // Laad de HTML-inhoud in de WebView, met het juiste MIME-type en karaktercodering.
        // baseUrl is null omdat we geen externe bronnen gebruiken en history is ook null,
        // omdat we geen geschiedenis willen bijhouden van de geladen pagina.
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)

        // webViewClient is een klasse die verantwoordelijk is voor het afhandelen van gebeurtenissen in de WebView
        webView.webViewClient = object : WebViewClient() {
            // Als de pagina is geladen, wordt deze functie aangeroepen
            override fun onPageFinished(view: WebView?, url: String?) {
                // printManager is een systeemservice die verantwoordelijk is voor het afdrukken van documenten
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                // createPrintDocumentAdapter maakt een adapter voor het afdrukken van de WebView
                val printAdapter = webView.createPrintDocumentAdapter(fileName)
                // print is de functie die het afdrukken start
                printManager.print(fileName, printAdapter, PrintAttributes.Builder().build())

                // Vraag de gebruiker om bevestiging voordat de PDF wordt verzonden
                val dialog = AlertDialog.Builder(context)
                    .setTitle("Bekijk de offerte")
                    .setMessage("Wilt u deze offerte per e-mail verzenden?")
                    .setPositiveButton("Ja") { _, _ ->
                        // Gebruiker accepteerde het, dus roep de callback aan met 'true'
                        onDialogResult(true)
                    }
                    .setNegativeButton("Nee") { _, _ ->
                        // Gebruiker weigerde, roep de callback aan met 'false'
                        onDialogResult(false)
                    }
                    .create()
                dialog.show()
            }
        }
    }
}