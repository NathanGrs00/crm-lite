package com.nmj_enterprise.crm_lite.ui.quote

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class QuoteViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "Hier komen de offertelijst"
    }
    val text: LiveData<String> = _text
}