package com.example.gramavaxi.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.gramavaxi.R
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RegisterAnimal(navController: NavController) {

    val context = LocalContext.current
    val green = Color(0xFF087A2E)

    val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    val userPref = context.getSharedPreferences(
        "GramaVaxiUser",
        Context.MODE_PRIVATE
    )

    var isKannada by remember {
        mutableStateOf(userPref.getBoolean("isKannada", false))
    }

    var animalName by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }

    var lastDate by remember { mutableStateOf("") }
    var nextDate by remember { mutableStateOf("") }

    var imageUri by remember { mutableStateOf<Uri?>(null) }

    var statusMessage by remember { mutableStateOf("") }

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

                statusMessage =
                    if (isKannada)
                        "✅ ಪ್ರಾಣಿ ಫೋಟೋ ಆಯ್ಕೆ ಮಾಡಲಾಗಿದೆ"
                    else
                        "✅ Animal photo selected"
            }
        }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.15f
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.88f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Button(
                    onClick = {
                        navController.navigate("home")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = green
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        if (isKannada)
                            "← ಮನೆಗೆ"
                        else
                            "← Back Home"
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Text(
                        if (isKannada)
                            "ಕನ್ನಡ"
                        else
                            "English",
                        color = green
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Switch(
                        checked = isKannada,
                        onCheckedChange = {

                            isKannada = it

                            userPref.edit()
                                .putBoolean("isKannada", it)
                                .apply()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text =
                    if (isKannada)
                        "ಪ್ರಾಣಿ ನೋಂದಣಿ"
                    else
                        "Animal Registration",
                fontSize = 28.sp,
                color = green
            )

            Text(
                text =
                    if (isKannada)
                        "ಪ್ರಾಣಿ ವಿವರಗಳನ್ನು ಫೋಟೋ ಜೊತೆ ಉಳಿಸಿ"
                    else
                        "Register animal details with photo",
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimalField(
                value = animalName,
                onValueChange = { animalName = it },
                label =
                    if (isKannada)
                        "ಪ್ರಾಣಿ ಹೆಸರು"
                    else
                        "Animal Name"
            )

            AnimalField(
                value = type,
                onValueChange = { type = it },
                label =
                    if (isKannada)
                        "ಪ್ರಾಣಿ ಪ್ರಕಾರ"
                    else
                        "Animal Type"
            )

            AnimalField(
                value = breed,
                onValueChange = { breed = it },
                label =
                    if (isKannada)
                        "ಜಾತಿ"
                    else
                        "Breed"
            )

            AnimalField(
                value = age,
                onValueChange = { age = it },
                label =
                    if (isKannada)
                        "ವಯಸ್ಸು"
                    else
                        "Age"
            )

            AnimalField(
                value = weight,
                onValueChange = { weight = it },
                label =
                    if (isKannada)
                        "ತೂಕ"
                    else
                        "Weight"
            )

            AnimalField(
                value = village,
                onValueChange = { village = it },
                label =
                    if (isKannada)
                        "ಗ್ರಾಮ"
                    else
                        "Village / Place"
            )

            AnimalField(
                value = lastDate,
                onValueChange = {

                    lastDate = it

                    try {

                        val date =
                            LocalDate.parse(it, formatter)

                        nextDate =
                            date.plusMonths(6)
                                .format(formatter)

                    } catch (e: Exception) {

                        nextDate = ""
                    }
                },
                label =
                    if (isKannada)
                        "ಕೊನೆಯ ಲಸಿಕೆ ದಿನಾಂಕ"
                    else
                        "Last Vaccine Date",
                placeholder = "dd-MM-yyyy"
            )

            AnimalField(
                value = nextDate,
                onValueChange = { },
                label =
                    if (isKannada)
                        "ಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕ"
                    else
                        "Next Vaccine Date",
                placeholder =
                    if (isKannada)
                        "ಸ್ವಯಂಚಾಲಿತ"
                    else
                        "Auto Generated"
            )

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(
                        Color(0xFFE8F5E9),
                        RoundedCornerShape(20.dp)
                    )
                    .clickable {

                        photoLauncher.launch(
                            arrayOf("image/*")
                        )
                    },
                contentAlignment = Alignment.Center
            ) {

                if (imageUri != null) {

                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                } else {

                    Text(
                        text =
                            if (isKannada)
                                "ಪ್ರಾಣಿ ಫೋಟೋ ಅಪ್ಲೋಡ್ ಮಾಡಲು ಟ್ಯಾಪ್ ಮಾಡಿ"
                            else
                                "Tap to Upload Animal Photo",
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {

                    if (animalName.isBlank()) {

                        statusMessage =
                            if (isKannada)
                                "❌ ಪ್ರಾಣಿ ಹೆಸರು ನಮೂದಿಸಿ"
                            else
                                "❌ Enter Animal Name"

                        return@Button
                    }

                    val oldHistory = userPref.getString("animal_history", "[]") ?: "[]"
                    val jsonArray = org.json.JSONArray(oldHistory)

                    val animalObject = org.json.JSONObject()
                    animalObject.put("name", animalName)
                    animalObject.put("type", type)
                    animalObject.put("breed", breed)
                    animalObject.put("age", age)
                    animalObject.put("weight", weight)
                    animalObject.put("village", village)
                    animalObject.put("lastDate", lastDate)
                    animalObject.put("nextDate", nextDate)
                    animalObject.put("photoUri", imageUri?.toString() ?: "")

                    jsonArray.put(animalObject)

                    userPref.edit()
                        .putString("animal_history", jsonArray.toString())
                        .apply()
                    statusMessage =
                        if (isKannada)
                            "✅ ಪ್ರಾಣಿ ವಿವರಗಳು ಉಳಿಸಲಾಗಿದೆ"
                        else
                            "✅ Animal Saved Successfully"

                    animalName = ""
                    type = ""
                    breed = ""
                    age = ""
                    weight = ""
                    village = ""
                    lastDate = ""
                    nextDate = ""
                    imageUri = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = green
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Text(
                    if (isKannada)
                        "ಪ್ರಾಣಿ ಉಳಿಸಿ"
                    else
                        "Save Animal"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    navController.navigate("pdf")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Text(
                    if (isKannada)
                        "PDF ವರದಿ"
                    else
                        "View PDF Report"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (statusMessage.isNotEmpty()) {

                Text(
                    text = statusMessage,
                    color = green,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun AnimalField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = ""
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        placeholder = {

            if (placeholder.isNotEmpty()) {

                Text(placeholder)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp)
    )
}