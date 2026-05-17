package com.example.gramavaxi.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.gramavaxi.R

@Composable
fun DiseaseAlert(navController: NavController) {

    val context = LocalContext.current
    val pref = context.getSharedPreferences("GramaVaxiUser", Context.MODE_PRIVATE)

    var languageKannada by remember {
        mutableStateOf(pref.getBoolean("isKannada", false))
    }

    var animalName by remember { mutableStateOf("") }
    var diseaseProblem by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val green = Color(0xFF087A2E)

    val photoLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                imageUri = uri

                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(id = R.drawable.disease_alert),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.18f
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
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 34.dp,
                    bottom = 24.dp
                )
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
                        if (languageKannada) "← ಮನೆಗೆ" else "← Back Home",
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (languageKannada) "ಕನ್ನಡ" else "English",
                        color = green,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Switch(
                        checked = languageKannada,
                        onCheckedChange = {
                            languageKannada = it
                            pref.edit()
                                .putBoolean("isKannada", it)
                                .apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = green
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (languageKannada) "ರೋಗ ಎಚ್ಚರಿಕೆ" else "Disease Alert",
                fontSize = 28.sp,
                color = green
            )

            Text(
                text = if (languageKannada)
                    "ಅನಾರೋಗ್ಯ ಪ್ರಾಣಿಯ ವಿವರಗಳನ್ನು ಕಳುಹಿಸಿ"
                else
                    "Send sick animal details to local vet",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = animalName,
                onValueChange = { animalName = it },
                label = {
                    Text(if (languageKannada) "ಪ್ರಾಣಿ ಹೆಸರು" else "Animal Name")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = diseaseProblem,
                onValueChange = { diseaseProblem = it },
                label = {
                    Text(if (languageKannada) "ರೋಗ ಸಮಸ್ಯೆ" else "Disease Problem")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = village,
                onValueChange = { village = it },
                label = {
                    Text(if (languageKannada) "ಗ್ರಾಮ" else "Village")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.LightGray.copy(alpha = 0.75f))
                    .clickable {
                        photoLauncher.launch(arrayOf("image/*"))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = "Animal Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        if (languageKannada)
                            "ಪ್ರಾಣಿಯ ಫೋಟೊ ಅಪ್‌ಲೋಡ್ ಮಾಡಲು ಟ್ಯಾಪ್ ಮಾಡಿ"
                        else
                            "Tap to Upload Animal Photo",
                        color = Color.DarkGray,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = {
                    val smsText =
                        if (languageKannada) {
                            "ಗ್ರಾಮ-ವ್ಯಾಕ್ಸಿ ರೋಗ ಎಚ್ಚರಿಕೆ:\nಪ್ರಾಣಿ ಹೆಸರು: $animalName\nರೋಗ ಸಮಸ್ಯೆ: $diseaseProblem\nಗ್ರಾಮ: $village\nದಯವಿಟ್ಟು ಪಶು ವೈದ್ಯರನ್ನು ಸಂಪರ್ಕಿಸಿ."
                        } else {
                            "Grama-Vaxi Disease Alert:\nAnimal Name: $animalName\nDisease Problem: $diseaseProblem\nVillage: $village\nPlease contact the veterinary doctor."
                        }

                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("smsto:")
                        putExtra("sms_body", smsText)
                    }

                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = green),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    if (languageKannada) "ಎಚ್ಚರಿಕೆ ಕಳುಹಿಸಿ  →" else "Send Alert  →",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }
    }
}