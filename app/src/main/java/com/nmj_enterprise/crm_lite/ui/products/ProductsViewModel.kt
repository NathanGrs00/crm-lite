package com.nmj_enterprise.crm_lite.ui.customers

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ProductsViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "Hier komt de productlijst"
    }
    val text: LiveData<String> = _text
}