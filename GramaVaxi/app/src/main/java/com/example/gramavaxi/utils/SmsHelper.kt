package com.example.gramavaxi.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

object SmsHelper {

    fun sendSmsToLoginNumber(
        context: Context,
        message: String
    ) {

        val pref =
            context.getSharedPreferences(
                "GramaVaxi",
                Context.MODE_PRIVATE
            )

        val mobileNumber =
            pref.getString("farmer_mobile", "") ?: ""

        if (mobileNumber.isBlank()) {
            return
        }

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        try {

            val smsManager = SmsManager.getDefault()

            smsManager.sendTextMessage(
                mobileNumber,
                null,
                message,
                null,
                null
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}