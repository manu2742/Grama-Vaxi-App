package com.example.gramavaxi.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class CampData(
    val month: String,
    val monthKn: String,
    val place: String,
    val placeKn: String,
    val time: String,
    val timeKn: String
)

@Composable
fun CampAlert(navController: NavController) {

    val context = LocalContext.current
    val green = Color(0xFF087A2E)

    val pref = context.getSharedPreferences("GramaVaxiUser", Context.MODE_PRIVATE)

    var isKannada by remember {
        mutableStateOf(pref.getBoolean("isKannada", false))
    }

    var friendNumber by remember { mutableStateOf("") }

    val camps = listOf(
        CampData("January", "ಜನವರಿ", "Mysuru Temple Square", "ಮೈಸೂರು ದೇವಾಲಯ ವೃತ್ತ", "10:00 AM", "ಬೆಳಿಗ್ಗೆ 10:00"),
        CampData("February", "ಫೆಬ್ರವರಿ", "Mandya Bus Stand", "ಮಂಡ್ಯ ಬಸ್ ನಿಲ್ದಾಣ", "10:30 AM", "ಬೆಳಿಗ್ಗೆ 10:30"),
        CampData("March", "ಮಾರ್ಚ್", "Kollegala Market", "ಕೊಳ್ಳೇಗಾಲ ಮಾರುಕಟ್ಟೆ", "11:00 AM", "ಬೆಳಿಗ್ಗೆ 11:00"),
        CampData("April", "ಏಪ್ರಿಲ್", "Tumakuru Center", "ತುಮಕೂರು ಕೇಂದ್ರ", "09:30 AM", "ಬೆಳಿಗ್ಗೆ 09:30"),
        CampData("May", "ಮೇ", "Hassan Main Road", "ಹಾಸನ ಮುಖ್ಯ ರಸ್ತೆ", "10:00 AM", "ಬೆಳಿಗ್ಗೆ 10:00"),
        CampData("June", "ಜೂನ್", "Shivamogga Temple", "ಶಿವಮೊಗ್ಗ ದೇವಸ್ಥಾನ", "11:30 AM", "ಬೆಳಿಗ್ಗೆ 11:30"),
        CampData("July", "ಜುಲೈ", "Belagavi Camp Area", "ಬೆಳಗಾವಿ ಕ್ಯಾಂಪ್ ಪ್ರದೇಶ", "10:00 AM", "ಬೆಳಿಗ್ಗೆ 10:00"),
        CampData("August", "ಆಗಸ್ಟ್", "Raichur Veterinary Office", "ರಾಯಚೂರು ಪಶು ವೈದ್ಯಕೀಯ ಕಚೇರಿ", "09:00 AM", "ಬೆಳಿಗ್ಗೆ 09:00"),
        CampData("September", "ಸೆಪ್ಟೆಂಬರ್", "Kolar Market Area", "ಕೋಲಾರ ಮಾರುಕಟ್ಟೆ ಪ್ರದೇಶ", "10:00 AM", "ಬೆಳಿಗ್ಗೆ 10:00"),
        CampData("October", "ಅಕ್ಟೋಬರ್", "Mangaluru Beach Road", "ಮಂಗಳೂರು ಬೀಚ್ ರಸ್ತೆ", "11:00 AM", "ಬೆಳಿಗ್ಗೆ 11:00"),
        CampData("November", "ನವೆಂಬರ್", "Dharwad Main Circle", "ಧಾರವಾಡ ಮುಖ್ಯ ವೃತ್ತ", "10:00 AM", "ಬೆಳಿಗ್ಗೆ 10:00"),
        CampData("December", "ಡಿಸೆಂಬರ್", "Bengaluru Rural Center", "ಬೆಂಗಳೂರು ಗ್ರಾಮೀಣ ಕೇಂದ್ರ", "09:30 AM", "ಬೆಳಿಗ್ಗೆ 09:30")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 12.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { navController.navigate("home") },
                colors = ButtonDefaults.buttonColors(containerColor = green),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    if (isKannada) "← ಮನೆಗೆ" else "← Back Home",
                    color = Color.White
                )
            }

            Button(
                onClick = {
                    isKannada = !isKannada
                    pref.edit().putBoolean("isKannada", isKannada).apply()
                },
                colors = ButtonDefaults.buttonColors(containerColor = green),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    if (isKannada) "English" else "ಕನ್ನಡ",
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            if (isKannada) "ಕ್ಯಾಂಪ್ ಎಚ್ಚರಿಕೆ" else "Camp Alert",
            fontSize = 26.sp,
            color = green
        )

        Text(
            if (isKannada) "ಮಾಸಿಕ ಪಶು ವೈದ್ಯಕೀಯ ಕ್ಯಾಂಪ್ ವಿವರಗಳು" else "Monthly veterinary camp details",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = friendNumber,
            onValueChange = { friendNumber = it },
            label = {
                Text(if (isKannada) "ಸ್ನೇಹಿತನ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ" else "Friend Mobile Number")
            },
            placeholder = {
                Text("9876543210")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(camps) { camp ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = if (isKannada)
                                "📢 ${camp.monthKn} ಕ್ಯಾಂಪ್"
                            else
                                "📢 ${camp.month} Camp",
                            fontSize = 20.sp,
                            color = green
                        )

                        Text(
                            if (isKannada)
                                "📍 ಸ್ಥಳ: ${camp.placeKn}"
                            else
                                "📍 Place: ${camp.place}"
                        )

                        Text(
                            if (isKannada)
                                "⏰ ಸಮಯ: ${camp.timeKn}"
                            else
                                "⏰ Time: ${camp.time}"
                        )

                        Text(
                            if (isKannada)
                                "👨‍⚕️ ವೈದ್ಯರು ನಾಳೆ ಬರುತ್ತಾರೆ"
                            else
                                "👨‍⚕️ Doctor arriving tomorrow"
                        )

                        Text(
                            if (isKannada)
                                "💉 ಸೇವೆ: ಕುರಿ/ಮೇಕೆ ಲಸಿಕೆ"
                            else
                                "💉 Service: Sheep/Goat vaccination"
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                val smsText =
                                    if (isKannada) {
                                        "ಗ್ರಾಮ-ವ್ಯಾಕ್ಸಿ ಕ್ಯಾಂಪ್ ಎಚ್ಚರಿಕೆ:\n${camp.placeKn} ನಲ್ಲಿ ಪಶು ವೈದ್ಯಕೀಯ ಕ್ಯಾಂಪ್.\nಸಮಯ: ${camp.timeKn}\nವೈದ್ಯರು ನಾಳೆ ಬರುತ್ತಾರೆ.\nಸೇವೆ: ಕುರಿ/ಮೇಕೆ ಲಸಿಕೆ"
                                    } else {
                                        "Grama-Vaxi Camp Alert:\nVeterinary camp at ${camp.place}.\nTime: ${camp.time}\nDoctor arriving tomorrow.\nService: Sheep/Goat vaccination"
                                    }

                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("smsto:$friendNumber")
                                    putExtra("sms_body", smsText)
                                }

                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = green),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                if (isKannada) "SMS ಮೂಲಕ ಎಚ್ಚರಿಕೆ ಹಂಚಿ" else "Share Alert by SMS",
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}