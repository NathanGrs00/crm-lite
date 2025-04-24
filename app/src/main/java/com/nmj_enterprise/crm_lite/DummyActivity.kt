package com.nmj_enterprise.crm_lite

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.controller.PdfController
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.model.QuoteLine
import com.google.firebase.Timestamp

//TODO: Deze class samenvoegen met de QuoteMutateActivity, geen dummy data meer, maar de data die
// al in de QuoteMutateActivity is ingevuld.
class DummyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dummy_test)

        val pdfController = PdfController()

        findViewById<Button>(R.id.btn_generate_pdf).setOnClickListener {
            val customer = Customer(
                id = "C001",
                userId = "1",
                fullName = "John Doe",
                email = "nathangeers2@gmail.com",
                street = "Main Street",
                houseNumber = "123",
                postalCode = "12345",
                place = "Cityville",
                country = "Countryland",
                phone = "123-456-7890",
                kvkNumber = "12345678",
                paymentMethod = "Credit Card",
                logoUrl = "",
                notes = ""
            )

            val user = User(
                companyName = "My Company",
                street = "Business Street",
                houseNumber = "456",
                postalCode = "67890",
                place = "Business City",
                country = "Businessland",
                phone = "123-456-7890",
                email = "info@mycompany.com",
                website = "www.mycompany.com",
                kvkNumber = "12345678",
                btwNumber = "NL123456789B01",
                ibanNumber = "NL91ABNA0417164300"
            )

            val product1 = Product(
                id = "P001",
                name = "Product 1",
                description = "Description of Product 1",
                price = 100.0
            )

            val product2 = Product(
                id = "P002",
                name = "Product 2",
                description = "Description of Product 2",
                price = 200.0
            )

            val quote = Quote(
                id = "Q001",
                userId = "1",
                customerId = "C001",
                createdDate = Timestamp.now(),
                lineItems = listOf(
                    QuoteLine(productId = "P001", quantity = 2, unitPrice = 100.0, taxPercent = 21.00),
                    QuoteLine(productId = "P002", quantity = 1, unitPrice = 200.0, taxPercent = 21.00)
                )
            )

            val productMap = mapOf(
                product1.id to product1,
                product2.id to product2
            )

            // Roep de controllerfunctie aan om de offerte te genereren en te verzenden
            pdfController.generateAndSendQuote(this, customer, user, quote, productMap)
        }
    }
}