package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.MotionEvent
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.controller.PdfController
import com.nmj_enterprise.crm_lite.controller.ProductController
import com.nmj_enterprise.crm_lite.controller.QuoteController
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Document
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import com.nmj_enterprise.crm_lite.service.ImagePickerService
import com.nmj_enterprise.crm_lite.ui.documents.DocumentAdapter
import com.nmj_enterprise.crm_lite.ui.quote.QuoteAdapter
import com.nmj_enterprise.crm_lite.ui.quote.QuoteCreateActivity
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils

// Deze activiteit toont het profiel van een klant.
class CustomerProfileActivity : AppCompatActivity() {
    // Globale variabelen
    private var toast = ToastMakerUtils
    private var customer: Customer? = null
    private lateinit var loadingDialog: LoadingScreenService
    private val imagePickerService = ImagePickerService()
    private val customerController = CustomerController(this)

    // De onCreate() functie wordt aangeroepen wanneer de activiteit wordt gemaakt.
    override fun onCreate( savedInstanceState: Bundle?) {
        // Haal de staat van de activiteit op, toen hij was afgesloten met Bundle?.
        super.onCreate(savedInstanceState)
        // Laat het laadscherm zien terwijl de klantgegevens worden opgehaald.
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        // Stel de lay-out in voor deze activiteit.
        setContentView(R.layout.activity_customer_profile)

        // Haal de gebruiker op uit Firebase Auth.
        val userId = FirebaseAuth.getInstance().uid!!
        // Haal de klantId op uit de intent. Dit kan niet null zijn,
        // omdat deze altijd wordt meegegeven vanuit de vorige activiteit.
        val customerId = intent.getStringExtra("customerId")!!

        // Haal de klant op uit de database.
        customerController.getCustomerById(customerId) { result ->
            // Als de methode succesvol is uitgevoerd, wordt de klant opgehaald.
            result.onSuccess { fetchedCustomer ->
                // Controleer of de klant niet null is.
                if (fetchedCustomer == null) {
                    // De klant is niet gevonden, geef een foutmelding weer.
                    toast.showShortToast(this, "Klant niet gevonden")
                    // Laadscherm sluiten.
                    loadingDialog.dismiss()
                    // Sluit de activiteit af.
                    finish()
                } else {
                    // De klant is gevonden, laad de klantgegevens in de UI.
                    customer = fetchedCustomer
                    loadCustomerData()
                    loadingDialog.dismiss()
                }
            }.onFailure {
                // Er is een fout opgetreden bij het ophalen van de klantgegevens.
                toast.showShortToast(this, "Fout bij het ophalen van klantgegevens")
                loadingDialog.dismiss()
                finish()
            }
        }

        // Knop om naar de klantdetails te gaan.
        val btnCustomerDetails = findViewById<Button>(R.id.btn_customerdetails)
        btnCustomerDetails.setOnClickListener {
            // Stuur naar het detailscherm van de klant.
            val intent = Intent(this, CustomerDetailsActivity::class.java)
            // Stuur de klantId mee naar de volgende activiteit.
            intent.putExtra("customerId", customerId)
            startActivity(intent)
        }

        // Opslaan van de notities over de klant.
        val btnCustomerNotes = findViewById<Button>(R.id.btn_notes_save)
        btnCustomerNotes.setOnClickListener{
            // savedNotes is de EditText waar de notities in staan.
            val savedNotes = findViewById<EditText>(R.id.et_notesfield)
            // customerController is de controller die de klantgegevens opslaat.
            val customerController = CustomerController(this)

            // Zet de nieuwe notities gelijk aan de notities van de klant.
            customer?.notes = savedNotes.text.toString()
            // Sla vervolgens de klant op in de database.
            // customer!!, want de klant mag op dit punt niet null zijn.
            customerController.updateCustomer(customer!!) { result ->
                // Succesmeldingen en foutmeldingen op basis van de uitkomst van de update.
                result.onSuccess {
                    toast.showShortToast(this, "Notities opgeslagen")
                }.onFailure {
                    toast.showShortToast(this, "Fout bij het opslaan van notities")
                }
            }
        }

        // ListView voor documenten
        // Zorgen dat de listview de juiste data heeft, maakt gebruik van de DocumentAdapter.
        val lvDocuments: ListView = findViewById(R.id.lv_documents)
        //TODO: Haal commentaar weg als documentController is geïmplementeerd
        //documentController.getDocumentList(customerId)
        val documentsList = listOf(
            //TODO: Wijzig naar dynamische lijst van alle documenten van een klant.
            Document(
                "1",
                "2",
                "5",
                "pdf",
                "https://mag.wcoomd.org/uploads/2018/05/blank.pdf"
            ),
            Document(
                "2",
                "2",
                "5",
                "docx",
                "https://mag.wcoomd.org/uploads/2018/05/blank.docx"
            )
        )

        // Zet de adapter van de listview naar de DocumentAdapter.
        val documentAdapter = DocumentAdapter(this, documentsList)
        lvDocuments.adapter = documentAdapter

        // Knop om een nieuw document te selecteren.
        val btnNewDocument = findViewById<Button>(R.id.btn_document_new)
        btnNewDocument.setOnClickListener {
            // Gaat naar functie, die "*/*" documenten kan ophalen.
            pickDocument.launch("*/*")
        }

        // --- ListView voor offertes ---
        // Zorgen dat de listview de juiste data heeft, maakt gebruik van de QuoteAdapter.
        val lvQuotes: ListView = findViewById(R.id.lv_quotes)
        val quoteController = QuoteController()
        // Haal de offertes op van de klant.
        quoteController.getQuoteListByCustomerId(userId, customerId) { result ->
            result.onSuccess { quotes ->
                // De callback van QuoteAdapter is de geselecteerde quote.
                val quoteAdapter = QuoteAdapter(this, quotes) { quote ->
                    // Als de quote null is, stop met uitvoeren.
                    if (quote == null) {
                        return@QuoteAdapter
                    }

                    // Om de offerte te openen, hebben we de klant, gebruiker en de producten nodig.
                    val userRepository = UserRepository()
                    val productController = ProductController(this)

                    // Haal de gebruiker op uit de database.
                    userRepository.getUserById(userId) { userResult ->
                        // Als de gebruiker null is, stop met uitvoeren.
                        userResult.onFailure { exception ->
                            toast.showShortToast(this,
                                "Fout bij het ophalen van de gebruiker: ${exception.message}")
                            return@onFailure
                        }

                        // Maak een gebruiker variabele aan.
                        // Als de gebruiker null is; stop met uitvoeren.
                        val user = userResult.getOrNull() ?: return@getUserById

                        // Als de klant op een of andere manier null is, stop met uitvoeren.
                        if (customer == null) {
                            toast.showShortToast(this,
                                "Geen klant gevonden")
                            return@getUserById
                        }

                        // Haal de producten op uit de offerte.
                        // Haal eerst de ids uit de Keys van de productQuantities. (Key, Value)
                        // De Keys zijn de producten, dus de id van het product moet worden opgehaald.
                        val productIds = quote.productQuantities.keys
                        // Gebruik de ids om de producten op te halen.
                        productController.getProductsByIds(productIds) { productResult ->
                            productResult.onFailure { exception ->
                                toast.showShortToast(this,
                                    "Fout bij het ophalen van producten: ${exception.message}")
                                return@getProductsByIds
                            }

                            // De producten zijn het resultaat, als het null is, stop met uitvoeren.
                            val products = productResult.getOrNull() ?: return@getProductsByIds
                            // Maak een Map aan van (Key, Value) = (productId, Product)
                            // associateBy() maakt een map van de producten met de productId als key.
                            val productMap = products.associateBy { it.id }

                            // Genereer de offerte en stuur deze naar de gebruiker.
                            val pdfController = PdfController()
                            pdfController.generateAndSendQuote(
                                this,
                                customer!!,
                                user,
                                quote,
                                productMap
                            )
                        }
                    }
                }
                lvQuotes.adapter = quoteAdapter
            }.onFailure {
                toast.showShortToast(this, "Fout bij het ophalen van offertes")
            }
        }


        val btnNewQuote = findViewById<Button>(R.id.btn_quote_new)
        btnNewQuote.setOnClickListener {
            val intent = Intent(this, QuoteCreateActivity::class.java)
            intent.putExtra("customerId", customerId)
            startActivity(intent)
        }

        val btnBack = findViewById<ImageView>(R.id.iv_back_button)
        btnBack.setOnClickListener {
            finish()
        }
    }

    // Deze functie laadt de klantgegevens in de UI.
    private fun loadCustomerData() {
        // Haal de naam van de klant op uit de lay-out.
        val tvCustomerName = findViewById<TextView>(R.id.tv_customerprofile_name)
        // Haal de profielfoto van de klant op uit de lay-out.
        val ivProfilePicture = findViewById<ImageView>(R.id.iv_profile_picture)
        // Haal de notities van de klant op uit de lay-out.
        val notes = findViewById<EditText>(R.id.et_notesfield)

        // --- Notitieveld ---
        // Zet de notities van de klant in het notitieveld.
        notes.setText(customer?.notes)
        // Zorg ervoor dat de notities kunnen scrollen.
        notes.movementMethod = ScrollingMovementMethod()

        // Als er een klant is, voer deze code uit.
        customer?.let {
            // Zet de naam van de klant in de TextView.
            tvCustomerName.text = it.fullName
            // Als de klant geen profielfoto heeft, gebruik dan een standaard afbeelding.
            if (it.logoUrl.isEmpty()) {
                ivProfilePicture.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.test_image_user, null)
                )
            // Als de klant wel een profielfoto heeft, laad deze dan in de ImageView.
            } else {
                // een bitmap ophalen van de base64 string.
                val bitmap = imagePickerService.loadImageFromBase64(it.logoUrl)
                // Als de bitmap niet null is, laad deze dan in de ImageView.
                bitmap?.let { bmp ->
                    // Gebruik daarvoor Glide, dit is een library die afbeeldingen kan laden.
                    Glide.with(this).load(bmp).into(ivProfilePicture)
                }
            }
        }
        // Zorg ervoor dat de notities kunnen scrollen.
        setupNotesScrolling(notes)
    }

    // Dit is nodig om te kunnen scrollen in de notities,
    // anders scroll je namelijk in de hele layout.
    private fun setupNotesScrolling(notes: EditText) {
        // Luistert of een gebruiker de notities aanraakt.
        notes.setOnTouchListener { view, event ->
            // view is de EditText waar de notities in staan.
            // event is de actie die de gebruiker uitvoert.
            // requestDisallowInterceptTouchEvent(true) zorgt ervoor dat de parent view niet kan scrollen.
            view.parent.requestDisallowInterceptTouchEvent(true)
            // Als de gebruiker zijn vinger omhoog haalt,
            if (event.action == MotionEvent.ACTION_UP) {
                // de parent view kan weer scrollen.
                view.parent.requestDisallowInterceptTouchEvent(false)
                // performClick() zorgt ervoor dat de EditText geklikt wordt.
                view.performClick()
            }
            false
        }
    }

    // Deze functie haalt een document op van de telefoon.
    // registerForActivityResult() zorgt er voor dat er een externe actie iets terug kan geven.
    // ActivityResultContracts.GetContent() krijgt "*/*" als parameter en kan elk type document ophalen.
    // Een Uri wordt teruggegeven, dit is de locatie van het document op de telefoon
    private val pickDocument = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        // uri is de URI van het geselecteerde document.
        if(uri != null) {
            // Toast zorgt ervoor dat de gebruiker een melding krijgt dat het document is toegevoegd.
            toast.showShortToast(this, "Document toegevoegd: $uri")
            // TODO: Voeg document toe aan de klant. Met DocumentController.
        } else {
            toast.showShortToast(this, "Geen document geselecteerd")
        }
    }
}