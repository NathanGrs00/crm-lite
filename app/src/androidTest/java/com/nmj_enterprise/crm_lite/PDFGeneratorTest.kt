package com.nmj_enterprise.crm_lite

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.nmj_enterprise.crm_lite.service.PDFGenerator
import org.junit.Assert.assertTrue
import org.junit.Test

class PDFGeneratorTest {

    @Test
    fun testGeneratePDF() {
        // Verkrijg de context van de applicatie
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Krijg de HTML-sjabloon (vervang dit straks door HTMLBuilder)
        val htmlTemplate = """
            <html>
                <head><title>Test PDF</title></head>
                <body>
                    <h1>Hello, PDF!</h1>
                    <p>This is a test PDF generation.</p>
                </body>
            </html>
        """.trimIndent()

        // Temp file naam voor de PDF
        val fileName = "test_pdf"

        // Instantieer de PDFGenerator
        val pdfGenerator = PDFGenerator()

        // Roep de generatePDF functie aan
        pdfGenerator.generatePDF(context, htmlTemplate, fileName) { pdfFile ->
            // Als er een PDF-bestand is aangemaakt, zet de test op succes.
            assertTrue("PDF file should be created", pdfFile != null && pdfFile.exists())

            // Verwijder het PDF-bestand na de test
            pdfFile?.delete()
        }
    }
}