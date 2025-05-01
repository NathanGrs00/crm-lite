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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_NoTitleBar_Fullscreen)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.setCancelable(false)
        return inflater.inflate(R.layout.dialogue_loading, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvGeneratedFact = view.findViewById<TextView>(R.id.tv_generated_fact)

        val queue = Volley.newRequestQueue(requireContext())
        val url = "https://uselessfacts.jsph.pl/api/v2/facts/random"

        val stringRequest = StringRequest(Request.Method.GET, url, { response ->
            try {
                val jsonObject = JSONObject(response)
                val fact = jsonObject.getString("text")
                tvGeneratedFact?.text = fact
            } catch (e: Exception) {
                tvGeneratedFact?.text = "Fout bij het verwerken van de quote."
            }
        }, { error ->
            tvGeneratedFact?.text = "Controleer je internetverbinding."
            error.printStackTrace()
        })

        queue.add(stringRequest)
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }
}