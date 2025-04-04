package com.nmj_enterprise.crm_lite.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class HomeViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "Hier komt de homepagina"
    }
    val text: LiveData<String> = _text
}