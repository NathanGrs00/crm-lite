package com.nmj_enterprise.crm_lite.utils

import android.content.Context
import android.widget.Toast

object ToastMakerUtils {
    fun showShortToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}