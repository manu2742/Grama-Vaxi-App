package com.example.gramavaxi.screens

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.gramavaxi.R
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.example.gramavaxi.utils.NotificationHelper
import com.example.gramavaxi.utils.VaccineReminderReceiver

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun VaccineCalendar(navController: NavController) {

    val context = LocalContext.current
    val pref = context.getSharedPreferences("GramaVaxiUser", Context.MODE_PRIVATE)

    var isKannada by remember {
        mutableStateOf(pref.getBoolean("isKannada", false))
    }

    val green = Color(0xFF087A2E)
    val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    var animalName by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var nextDate by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }

    val vaccineList = remember { mutableStateListOf<String>() }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            statusMessage = if (granted) {
                if (isKannada) "ಅನುಮತಿ ನೀಡಲಾಗಿದೆ" else "Notification permission granted"
            } else {
                if (isKannada) "ದಯವಿಟ್ಟು ನೋಟಿಫಿಕೇಶನ್ ಅನುಮತಿ ನೀಡಿ" else "Please allow notification permission"
            }
        }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.vaccine_calendar),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.90f
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.78f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 34.dp, bottom = 24.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isKannada) "ಕನ್ನಡ" else "English",
                        color = green,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Switch(
                        checked = isKannada,
                        onCheckedChange = {
                            isKannada = it
                            pref.edit().putBoolean("isKannada", it).apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = green
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (isKannada) "ಲಸಿಕೆ ಕ್ಯಾಲೆಂಡರ್" else "Vaccine Calendar",
                fontSize = 28.sp,
                color = green,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (isKannada)
                    "ಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕವನ್ನು ಸ್ವಯಂಚಾಲಿತವಾಗಿ ತೋರಿಸುತ್ತದೆ"
                else
                    "Automatically sends alert 3 days before next vaccination",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = animalName,
                onValueChange = { animalName = it },
                label = {
                    Text(if (isKannada) "ಪ್ರಾಣಿ ಹೆಸರು" else "Animal Name")
                },
                placeholder = {
                    Text(if (isKannada) "ಉದಾ: ಹಸು 1" else "Example: Cow 1")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = currentDate,
                onValueChange = { currentDate = it },
                label = {
                    Text(if (isKannada) "ಈಗಿನ ಲಸಿಕೆ ದಿನಾಂಕ" else "Current Vaccination Date")
                },
                placeholder = { Text("dd-MM-yyyy  Example: 12-04-2026") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (animalName.isBlank() || currentDate.isBlank()) {
                        statusMessage = if (isKannada)
                            "❌ ಪ್ರಾಣಿಯ ಹೆಸರು ಮತ್ತು ಲಸಿಕೆ ದಿನಾಂಕ ನಮೂದಿಸಿ"
                        else
                            "❌ Enter animal name and vaccination date"
                        return@Button
                    }

                    try {
                        val cleanDate = currentDate.trim()
                        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
                        val enteredDate = LocalDate.parse(cleanDate, formatter)

                        val nextVaccineDate = enteredDate.plusMonths(6)
                        nextDate = nextVaccineDate.format(formatter)

                        val alertDate = nextVaccineDate.minusDays(3).format(formatter)

                        vaccineList.add(
                            "$animalName | Current: $cleanDate | Next: $nextDate | Alert: $alertDate"
                        )

                        statusMessage = if (isKannada)
                            "✅ ಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕ: $nextDate"
                        else
                            "✅ Next vaccination date: $nextDate"

                    } catch (e: Exception) {
                        statusMessage = if (isKannada)
                            "❌ ದಿನಾಂಕವನ್ನು ಈ ರೀತಿ ನಮೂದಿಸಿ: 12-04-2026"
                        else
                            "❌ Enter date like this: 12-04-2026"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = green),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isKannada)
                        "ಮುಂದಿನ ದಿನಾಂಕ ರಚಿಸಿ"
                    else
                        "Generate Next Date",
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val message =
                        if (isKannada) {
                            "🐄 ಗ್ರಾಮ-ವ್ಯಾಕ್ಸಿ ಲಸಿಕೆ ಎಚ್ಚರಿಕೆ\n\nಪ್ರಿಯ ರೈತರೆ,\nನಿಮ್ಮ $animalName ಪ್ರಾಣಿಗೆ 3 ದಿನಗಳಲ್ಲಿ ಮುಂದಿನ ಲಸಿಕೆ ಇದೆ.\nಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕ: ${if (nextDate.isNotBlank()) nextDate else "ಮುಂದಿನ ದಿನಾಂಕ"}\nನಿಮ್ಮ ಪಶುಗಳ ಆರೋಗ್ಯಕ್ಕಾಗಿ ಸಮಯಕ್ಕೆ ಸರಿಯಾಗಿ ಲಸಿಕೆ ಹಾಕಿಸಿ."
                        } else {
                            "🐄 Grama-Vaxi Vaccination Alert\n\nDear Farmer,\nYour animal $animalName has next vaccination in 3 days.\nNext Vaccination Date: ${if (nextDate.isNotBlank()) nextDate else "Upcoming"}\nPlease vaccinate on time to keep livestock healthy."
                        }

                    NotificationHelper(context).showNotification(
                        title = if (isKannada) "ಗ್ರಾಮ-ವ್ಯಾಕ್ಸಿ ಲಸಿಕೆ ಎಚ್ಚರಿಕೆ" else "Grama-Vaxi Vaccination Alert",
                        message = message
                    )

                    statusMessage =
                        if (isKannada) "ಪರೀಕ್ಷಾ ನೋಟಿಫಿಕೇಶನ್ ಕಳುಹಿಸಲಾಗಿದೆ"
                        else "Test notification sent"
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (isKannada) "ಈಗ ನೋಟಿಫಿಕೇಶನ್ ಪರೀಕ್ಷಿಸಿ" else "Test Notification Now",
                    color = Color.White
                )
            }

            if (statusMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(statusMessage, color = green, fontSize = 14.sp)
            }

            if (nextDate.isNotBlank()) {
                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (isKannada) "ಫಲಿತಾಂಶ" else "Result",
                            fontSize = 22.sp,
                            color = green,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(if (isKannada) "ಪ್ರಾಣಿ ಹೆಸರು: $animalName" else "Animal Name: $animalName")
                        Text(if (isKannada) "ಈಗಿನ ಲಸಿಕೆ ದಿನಾಂಕ: $currentDate" else "Current Vaccine Date: $currentDate")
                        Text(if (isKannada) "ಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕ: $nextDate" else "Next Vaccine Date: $nextDate")

                        val markedDate = LocalDate.parse(nextDate, formatter)
                        Text(
                            if (isKannada)
                                "ಎಚ್ಚರಿಕೆ ದಿನಾಂಕ: ${markedDate.minusDays(3).format(formatter)}"
                            else
                                "Alert Date: ${markedDate.minusDays(3).format(formatter)}"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                val markedDate = LocalDate.parse(nextDate, formatter)
                val daysInMonth = markedDate.lengthOfMonth()

                Text(
                    text = if (isKannada)
                        "ಕ್ಯಾಲೆಂಡರ್ ಗುರುತು - ${markedDate.month} ${markedDate.year}"
                    else
                        "Calendar Mark - ${markedDate.month} ${markedDate.year}",
                    fontSize = 20.sp,
                    color = green,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        var day = 1

                        while (day <= daysInMonth) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                repeat(7) {
                                    if (day <= daysInMonth) {
                                        val isMarked = day == markedDate.dayOfMonth

                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isMarked) green else Color(0xFFEFEFEF)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = day.toString(),
                                                color = if (isMarked) Color.White else Color.DarkGray
                                            )
                                        }

                                        day++
                                    } else {
                                        Spacer(modifier = Modifier.size(38.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Text(
                            text = if (isKannada)
                                "🟢 ಹಸಿರು ದಿನಾಂಕ = ಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕ"
                            else
                                "🟢 Green date = Next vaccination date",
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (isKannada) "ಉಳಿಸಿದ ಲಸಿಕೆ ದಿನಾಂಕಗಳು" else "Saved Vaccine Dates",
                fontSize = 22.sp,
                color = green,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            vaccineList.forEach {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun scheduleVaccineReminder(
    context: Context,
    animalName: String,
    nextVaccineDate: LocalDate,
    formatter: DateTimeFormatter
) {
    val alertDateTime = nextVaccineDate.minusDays(3).atTime(9, 0)
    val triggerTime = alertDateTime
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

    val intent = Intent(context, VaccineReminderReceiver::class.java).apply {
        putExtra("animalName", animalName)
        putExtra("nextDate", nextVaccineDate.format(formatter))
    }

    val pendingIntent = PendingIntent.getBroadcast(
        context,
        (animalName + nextVaccineDate.toString()).hashCode(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    if (triggerTime <= System.currentTimeMillis()) {
        NotificationHelper(context).showNotification(
            title = "Grama-Vaxi Vaccination Alert",
            message = "Vaccination alert saved successfully."
        )
    } else {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }
}