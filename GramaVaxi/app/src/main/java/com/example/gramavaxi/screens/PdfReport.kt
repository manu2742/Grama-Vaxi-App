package com.example.gramavaxi.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.gramavaxi.R
import org.json.JSONArray

@Composable
fun PdfReport(navController: NavController) {

    val context = LocalContext.current
    val pref = context.getSharedPreferences("AnimalHistoryFile", Context.MODE_PRIVATE)
    val userPref = context.getSharedPreferences("GramaVaxiUser", Context.MODE_PRIVATE)

    var isKannada by remember {
        mutableStateOf(userPref.getBoolean("isKannada", false))
    }

    val green = Color(0xFF087A2E)
    val historyString = pref.getString("animal_history", "[]") ?: "[]"
    val array = JSONArray(historyString)

    val list = mutableListOf<Map<String, String>>()

    for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        list.add(
            mapOf(
                "name" to obj.optString("name"),
                "type" to obj.optString("type"),
                "breed" to obj.optString("breed"),
                "age" to obj.optString("age"),
                "weight" to obj.optString("weight"),
                "village" to obj.optString("village"),
                "lastDate" to obj.optString("lastDate"),
                "nextDate" to obj.optString("nextDate"),
                "photoUri" to obj.optString("photoUri")
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.20f
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.84f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 18.dp, top = 34.dp, bottom = 18.dp)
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
                        if (isKannada) "ಕನ್ನಡ" else "English",
                        color = green,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Switch(
                        checked = isKannada,
                        onCheckedChange = {
                            isKannada = it
                            userPref.edit().putBoolean("isKannada", it).apply()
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
                text = if (isKannada) "ಪ್ರಾಣಿ ವರದಿ ಮತ್ತು PDF" else "Animal History & PDF Report",
                fontSize = 25.sp,
                color = green,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (isKannada)
                    "ನೋಂದಾಯಿಸಿದ ಪ್ರಾಣಿಗಳ ವಿವರಗಳು"
                else
                    "Registered animal details with photo",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (list.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(Color.White.copy(alpha = 0.94f)),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Text(
                        text = if (isKannada)
                            "ಇನ್ನೂ ಯಾವುದೇ ಪ್ರಾಣಿ ವಿವರಗಳು ಇಲ್ಲ."
                        else
                            "No animal history found yet.",
                        modifier = Modifier.padding(20.dp),
                        color = Color.DarkGray
                    )
                }
            } else {
                LazyColumn {
                    items(list) { item ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(Color.White.copy(alpha = 0.96f)),
                            elevation = CardDefaults.cardElevation(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {

                                Row(verticalAlignment = Alignment.CenterVertically) {

                                    val photo = item["photoUri"] ?: ""

                                    if (photo.isNotBlank()) {
                                        Image(
                                            painter = rememberAsyncImagePainter(Uri.parse(photo)),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(95.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.logo),
                                            contentDescription = null,
                                            modifier = Modifier.size(95.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column {
                                        Text(
                                            item["name"] ?: "",
                                            fontSize = 22.sp,
                                            color = green,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            if (isKannada)
                                                "ಪ್ರಾಣಿ ಪ್ರಕಾರ: ${item["type"]}"
                                            else
                                                "Type: ${item["type"]}",
                                            color = Color.DarkGray
                                        )

                                        Text(
                                            if (isKannada)
                                                "ಗ್ರಾಮ: ${item["village"]}"
                                            else
                                                "Village: ${item["village"]}",
                                            color = Color.DarkGray
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(if (isKannada) "ಜಾತಿ: ${item["breed"]}" else "Breed: ${item["breed"]}")
                                Text(if (isKannada) "ವಯಸ್ಸು: ${item["age"]}" else "Age: ${item["age"]}")
                                Text(if (isKannada) "ತೂಕ: ${item["weight"]}" else "Weight: ${item["weight"]}")
                                Text(if (isKannada) "ಕೊನೆಯ ಲಸಿಕೆ: ${item["lastDate"]}" else "Last Vaccine: ${item["lastDate"]}")
                                Text(if (isKannada) "ಮುಂದಿನ ಲಸಿಕೆ: ${item["nextDate"]}" else "Next Vaccine: ${item["nextDate"]}")

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        createAnimalPdf(context, item, isKannada)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = green),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (isKannada) "PDF ಡೌನ್‌ಲೋಡ್ ಮಾಡಿ" else "Download PDF",
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun createAnimalPdf(
    context: Context,
    item: Map<String, String>,
    isKannada: Boolean
) {
    val pdf = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdf.startPage(pageInfo)

    val canvas = page.canvas
    val paint = Paint()

    paint.textSize = 26f
    paint.isFakeBoldText = true
    canvas.drawText("Grama-Vaxi Animal Report", 50f, 60f, paint)

    paint.isFakeBoldText = false
    paint.textSize = 16f

    val photoUri = item["photoUri"] ?: ""

    if (photoUri.isNotBlank()) {
        try {
            val inputStream = context.contentResolver.openInputStream(Uri.parse(photoUri))
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val scaledBitmap = android.graphics.Bitmap.createScaledBitmap(bitmap, 160, 130, true)
            canvas.drawBitmap(scaledBitmap, 380f, 90f, paint)
        } catch (_: Exception) {
        }
    }

    var y = 130f

    fun drawLine(label: String, value: String?) {
        canvas.drawText("$label: ${value ?: ""}", 50f, y, paint)
        y += 35f
    }

    drawLine(if (isKannada) "Animal Name / ಪ್ರಾಣಿ ಹೆಸರು" else "Animal Name", item["name"])
    drawLine(if (isKannada) "Type / ಪ್ರಕಾರ" else "Type", item["type"])
    drawLine(if (isKannada) "Breed / ಜಾತಿ" else "Breed", item["breed"])
    drawLine(if (isKannada) "Age / ವಯಸ್ಸು" else "Age", item["age"])
    drawLine(if (isKannada) "Weight / ತೂಕ" else "Weight", item["weight"])
    drawLine(if (isKannada) "Village / ಗ್ರಾಮ" else "Village", item["village"])
    drawLine(if (isKannada) "Last Vaccine / ಕೊನೆಯ ಲಸಿಕೆ" else "Last Vaccine", item["lastDate"])
    drawLine(if (isKannada) "Next Vaccine / ಮುಂದಿನ ಲಸಿಕೆ" else "Next Vaccine", item["nextDate"])

    y += 30f
    paint.textSize = 14f
    canvas.drawText(
        if (isKannada)
            "Note: Please contact veterinary doctor for serious animal health issues."
        else
            "Note: Please contact veterinary doctor for serious animal health issues.",
        50f,
        y,
        paint
    )

    pdf.finishPage(page)

    val fileName = "GramaVaxi_${item["name"]}_Report.pdf"

    val values = android.content.ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
    }

    val resolver = context.contentResolver
    val uri = resolver.insert(
        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
        values
    )

    if (uri != null) {
        resolver.openOutputStream(uri)?.use { output ->
            pdf.writeTo(output)
        }

        Toast.makeText(
            context,
            if (isKannada) "PDF Downloads ಫೋಲ್ಡರ್‌ಗೆ ಉಳಿಸಲಾಗಿದೆ" else "PDF downloaded in Downloads folder",
            Toast.LENGTH_LONG
        ).show()
    } else {
        Toast.makeText(
            context,
            if (isKannada) "PDF ಡೌನ್‌ಲೋಡ್ ವಿಫಲವಾಗಿದೆ" else "PDF download failed",
            Toast.LENGTH_LONG
        ).show()
    }

    pdf.close()
}