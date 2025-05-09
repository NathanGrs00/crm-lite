package com.nmj_enterprise.crm_lite.service

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.nmj_enterprise.crm_lite.R
import org.json.JSONObject

class LoadingScreenService : DialogFragment() {
    // Als de class wordt aangemaakt, wordt dit uitgevoerd
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Zorg ervoor dat de dialoog geen balkjes heeft
        setStyle(STYLE_NORMAL, android.R.style.Theme_NoTitleBar_Fullscreen)
    }

    // Wanneer de dialoog wordt aangemaakt, wordt dit uitgevoerd
    override fun onCreateView(
        // inflater is een object dat de layout kan omzetten naar een View
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // dialog is een object dat de dialoog weergeeft
        // window is een object dat de eigenschappen van de dialoog weergeeft
        // setBackgroundDrawable is een functie die de achtergrond van de dialoog instelt,
        // in dit geval op transparant
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Hij is niet weg te klikken
        dialog?.setCancelable(false)
        // Return de layout van de dialoog
        return inflater.inflate(R.layout.dialogue_loading, container, false)
    }

    // Wanneer de dialoog is aangemaakt, wordt dit uitgevoerd
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Haal de TextView op uit de layout
        val tvGeneratedFact = view.findViewById<TextView>(R.id.tv_generated_fact)

        // Wachtrij voor verzoeken van Volley
        val queue = Volley.newRequestQueue(requireContext())
        // URL van de API
        val url = "https://uselessfacts.jsph.pl/api/v2/facts/random"

        // Maak een nieuw verzoek aan de API, methode GET om op te halen.
        val stringRequest = StringRequest(Request.Method.GET, url, { response ->
            // Als er response is, parse het als JSON
            try {
                val jsonObject = JSONObject(response)
                // Haal de tekst op uit de JSON
                // (Hier zou je normaal Gson gebruiken om modellen te vullen)
                val fact = jsonObject.getString("text")
                // Zet de tekst in de TextView
                tvGeneratedFact?.text = fact
            } catch (e: Exception) {
                // Als er een fout is, zet de tekst in de TextView
                tvGeneratedFact?.text = "Fout bij het verwerken van de quote."
            }
        }, { error ->
            // Als er geen response is, zet deze tekst in de TextView
            tvGeneratedFact?.text = "Controleer je internetverbinding."
            // Print de fout in de console
            error.printStackTrace()
        })
        // Voeg het verzoek toe aan de wachtrij
        queue.add(stringRequest)
    }

    // Wanneer de dialoog wordt gestart, wordt dit uitgevoerd
    override fun onStart() {
        super.onStart()
        // Zorg ervoor dat de dialoog de volledige breedte en hoogte van het scherm gebruikt
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }
}