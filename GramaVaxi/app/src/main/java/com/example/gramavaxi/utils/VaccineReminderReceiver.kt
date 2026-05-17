package com.example.gramavaxi.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class VaccineReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val animalName = intent.getStringExtra("animalName") ?: "Animal"
        val nextDate = intent.getStringExtra("nextDate") ?: "Upcoming Date"

        val message =
            "🐄 Grama-Vaxi Vaccination Alert\n\n" +
                    "Dear Farmer,\n" +
                    "Your animal $animalName has next vaccination in 3 days.\n" +
                    "Next Vaccination Date: $nextDate\n" +
                    "Please vaccinate on time to keep livestock healthy.\n\n" +
                    "🐄 ಗ್ರಾಮ-ವ್ಯಾಕ್ಸಿ ಲಸಿಕೆ ಎಚ್ಚರಿಕೆ\n\n" +
                    "ಪ್ರಿಯ ರೈತರೆ,\n" +
                    "ನಿಮ್ಮ $animalName ಪ್ರಾಣಿಗೆ 3 ದಿನಗಳಲ್ಲಿ ಮುಂದಿನ ಲಸಿಕೆ ಇದೆ.\n" +
                    "ಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕ: $nextDate\n" +
                    "ನಿಮ್ಮ ಪಶುಗಳ ಆರೋಗ್ಯಕ್ಕಾಗಿ ಸಮಯಕ್ಕೆ ಸರಿಯಾಗಿ ಲಸಿಕೆ ಹಾಕಿಸಿ."

        NotificationHelper(context).showNotification(
            "Grama-Vaxi Alert",
            message,
        )
        val pref = context.getSharedPreferences("GramaVaxi", Context.MODE_PRIVATE)
        val mobileNumber = pref.getString("farmer_mobile", "") ?: ""

        if (mobileNumber.isNotBlank()) {

            SmsHelper.sendSmsToLoginNumber(context, message)

            NotificationHelper(context).showNotification(
                "SMS Sent",
                "Alert SMS sent to $mobileNumber"
            )

        } else {

            NotificationHelper(context).showNotification(
                "SMS Failed",
                "Login mobile number not found"
            )
        }
    }
}