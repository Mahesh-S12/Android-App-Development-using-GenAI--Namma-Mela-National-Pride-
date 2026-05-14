package com.nammamela.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object UpiManager {
    private const val PAYEE_VPA = "nammamela@upi"
    private const val PAYEE_NAME = "Namma-Mela Theater"
    private const val CURRENCY_CODE = "INR"

    fun initiatePayment(
        context: Context,
        amount: Double,
        transactionId: String,
        note: String
    ) {
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", PAYEE_VPA)
            .appendQueryParameter("pn", PAYEE_NAME)
            .appendQueryParameter("mc", "")
            .appendQueryParameter("tid", transactionId)
            .appendQueryParameter("tr", transactionId)
            .appendQueryParameter("tn", note)
            .appendQueryParameter("am", String.format("%.2f", amount))
            .appendQueryParameter("cu", CURRENCY_CODE)
            .build()

        val upiPayIntent = Intent(Intent.ACTION_VIEW)
        upiPayIntent.data = uri

        val chooser = Intent.createChooser(upiPayIntent, "Pay with")
        
        if (chooser.resolveActivity(context.packageManager) != null) {
            context.startActivity(chooser)
        } else {
            Toast.makeText(context, "No UPI app found, please install one to continue", Toast.LENGTH_SHORT).show()
        }
    }
}
