package com.example.gramavaxi.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.gramavaxi.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun AiSuggestion(navController: NavController) {

    val context = LocalContext.current
    val pref = context.getSharedPreferences("GramaVaxiUser", android.content.Context.MODE_PRIVATE)

    var isKannada by remember {
        mutableStateOf(pref.getBoolean("isKannada", false))
    }

    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val green = Color(0xFF087A2E)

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
                .background(Color.White.copy(alpha = 0.86f))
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
                        text = if (isKannada) "← ಮನೆಗೆ" else "← Back Home",
                        color = Color.White
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isKannada) "ಕನ್ನಡ" else "English",
                        color = green,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Switch(
                        checked = isKannada,
                        onCheckedChange = {
                            isKannada = it
                            pref.edit().putBoolean("isKannada", it).apply()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (isKannada) "AI ಪಶು ಆರೋಗ್ಯ ಸಲಹೆ" else "AI Animal Health Guide",
                fontSize = 27.sp,
                color = green,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (isKannada)
                    "ಲಸಿಕೆ, ರೋಗ ಮತ್ತು ಪಶು ಆರೈಕೆ ಬಗ್ಗೆ ಕೇಳಿ"
                else
                    "Ask about vaccination, disease and animal care",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {

                    Image(
                        painter = painterResource(id = R.drawable.ai_suggestion),
                        contentDescription = null,
                        modifier = Modifier
                            .size(110.dp)
                            .align(Alignment.CenterHorizontally),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isLoading) {
                        CircularProgressIndicator(
                            color = green,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    } else {
                        Text(
                            text = if (answer.isEmpty()) {
                                if (isKannada)
                                    "ನಮಸ್ಕಾರ ರೈತರೆ 👋\nನಿಮ್ಮ ಪಶು ಆರೋಗ್ಯ ಪ್ರಶ್ನೆಯನ್ನು ಕೇಳಿ."
                                else
                                    "Hello Farmer 👋\nAsk your animal health question."
                            } else {
                                answer
                            },
                            fontSize = 16.sp,
                            color = Color.DarkGray,
                            lineHeight = 23.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    placeholder = {
                        Text(
                            if (isKannada) "ಪ್ರಶ್ನೆ ಕೇಳಿ..." else "Ask your question..."
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        val userQuestion = question.trim()

                        if (userQuestion.isEmpty()) {
                            answer = if (isKannada)
                                "ದಯವಿಟ್ಟು ಪ್ರಶ್ನೆ ಕೇಳಿ."
                            else
                                "Please ask a question."
                            return@Button
                        }

                        scope.launch {
                            isLoading = true

                            // show typed question immediately on chat page
                            answer = if (isKannada)
                                "ನಿಮ್ಮ ಪ್ರಶ್ನೆ: $userQuestion\n\nಉತ್ತರ ತಯಾರಾಗುತ್ತಿದೆ..."
                            else
                                "Your question: $userQuestion\n\nPreparing answer..."

                            val result = askGeminiAI(userQuestion, isKannada)

                            answer = result

                            // clear keyboard text after sending
                            question = ""

                            isLoading = false
                        }
                        scope.launch {
                            isLoading = true
                            answer = askGeminiAI(question, isKannada)
                            isLoading = false
                        }
                    },
                    modifier = Modifier.size(58.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = green)
                ) {
                    Text("➤", color = Color.White, fontSize = 22.sp)
                }
            }
        }
    }
}

suspend fun askGeminiAI(question: String, isKannada: Boolean): String {
    return withContext(Dispatchers.IO) {
        try {
            val apiKey = "PASTE_YOUR_API_KEY_HERE"

            val languageInstruction =
                if (isKannada) "Reply only in Kannada language."
                else "Reply only in English language."

            val prompt = """
                You are Grama-Vaxi AI Veterinary Assistant for farmers.

                Answer only questions related to:
                - cow, goat, sheep health
                - livestock vaccination
                - animal disease symptoms
                - animal care
                - farmer support

                Keep answer simple, practical and safe.
                Do not give dangerous medicine dosage.
                Always suggest contacting veterinary doctor for serious symptoms.

                $languageInstruction

                Farmer question:
                $question
            """.trimIndent()

            val json = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )
            }

            val body = json.toString()
                .toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey")
                .post(body)
                .build()

            val client = OkHttpClient()
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext offlineAnimalAnswer(question, isKannada)
            }

            val resultJson = JSONObject(responseBody)

            resultJson
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

        } catch (e: Exception) {
            offlineAnimalAnswer(question, isKannada)
        }
    }
}

fun offlineAnimalAnswer(question: String, isKannada: Boolean): String {

    val q = question.lowercase()

    return if (isKannada) {
        when {
            q.contains("feaver") || q.contains("ಜ್ವರ") ->
                """
ಹಸುವಿಗೆ ಜ್ವರ ಇದ್ದರೆ:
• ಪ್ರಾಣಿಯನ್ನು ತಂಪಾದ ಮತ್ತು ಸ್ವಚ್ಛ ಸ್ಥಳದಲ್ಲಿ ಇರಿಸಿ.
• ಸಾಕಷ್ಟು ಶುದ್ಧ ನೀರು ನೀಡಿ.
• ಹಸಿವು ಕಡಿಮೆ ಇದ್ದರೆ ಮೃದುವಾದ ಆಹಾರ ನೀಡಿ.
• ದೇಹ ತುಂಬಾ ಬಿಸಿಯಾಗಿದ್ದರೆ ತಕ್ಷಣ ಪಶುವೈದ್ಯರನ್ನು ಸಂಪರ್ಕಿಸಿ.
• ಜ್ವರವು ಸೋಂಕಿನ ಲಕ್ಷಣವಾಗಿರಬಹುದು.
• ಸಮಯಕ್ಕೆ ಲಸಿಕೆ ಹಾಕಿಸುವುದು ಬಹಳ ಮುಖ್ಯ.
                """.trimIndent()

            q.contains("why need to vaccinate") || q.contains("vaccination") || q.contains("ಲಸಿಕೆ") ->
                """
ಪ್ರಾಣಿಗಳ ಆರೋಗ್ಯಕ್ಕಾಗಿ ಲಸಿಕೆ ಬಹಳ ಮುಖ್ಯ:
• ಸಮಯಕ್ಕೆ ಸರಿಯಾಗಿ ಲಸಿಕೆ ಹಾಕಿಸಿ.
• FMD, HS, BQ ಮುಂತಾದ ರೋಗಗಳಿಗೆ ಲಸಿಕೆ ಅಗತ್ಯ.
• ಲಸಿಕೆ ದಿನಾಂಕವನ್ನು ದಾಖಲಿಸಿ.
• ಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕವನ್ನು ಮರೆಯಬೇಡಿ.
• ಪಶುವೈದ್ಯರ ಸಲಹೆಯಂತೆ ಲಸಿಕೆ ಹಾಕಿಸಿ.
                """.trimIndent()

            q.contains("cough") || q.contains("ಕೆಮ್ಮು") ->
                """
ಪ್ರಾಣಿಗೆ ಕೆಮ್ಮು ಇದ್ದರೆ:
• ಧೂಳು ಮತ್ತು ಚಳಿ ಗಾಳಿಯಿಂದ ದೂರ ಇಡಿ.
• ಸ್ವಚ್ಛ ನೀರು ಮತ್ತು ಆಹಾರ ನೀಡಿ.
• ಶೆಡ್‌ನಲ್ಲಿ ಗಾಳಿಯಾಡುವ ವ್ಯವಸ್ಥೆ ಇರಲಿ.
• ಉಸಿರಾಟ ತೊಂದರೆ ಇದ್ದರೆ ಪಶುವೈದ್ಯರನ್ನು ಸಂಪರ್ಕಿಸಿ.
                """.trimIndent()

            q.contains("milk getting reduce") || q.contains("ಹಾಲು") ->
                """
ಹಾಲು ಕಡಿಮೆ ಆಗಲು ಕಾರಣಗಳು:
• ಆಹಾರ ಕೊರತೆ
• ಜ್ವರ ಅಥವಾ ಸೋಂಕು
• ನೀರಿನ ಕೊರತೆ
• ಖನಿಜಗಳ ಕೊರತೆ

ಪರಿಹಾರ:
• ಸಮತೋಲನ ಆಹಾರ ನೀಡಿ.
• ಹಸಿರು ಮೇವು ನೀಡಿ.
• ಖನಿಜ ಮಿಶ್ರಣ ನೀಡಿ.
• ಸಾಕಷ್ಟು ಶುದ್ಧ ನೀರು ನೀಡಿ.
                """.trimIndent()

            q.contains("diarrhea") || q.contains("loose") || q.contains("ಭೇದಿ") ->
                """
ಭೇದಿ ಇದ್ದರೆ:
• ಸಾಕಷ್ಟು ನೀರು ನೀಡಿ.
• ಹಾಳಾದ ಆಹಾರ ನೀಡಬೇಡಿ.
• ಶೆಡ್ ಸ್ವಚ್ಛವಾಗಿರಲಿ.
• ರಕ್ತ ಅಥವಾ ನಿರಂತರ ಭೇದಿ ಕಂಡರೆ ವೈದ್ಯರನ್ನು ಸಂಪರ್ಕಿಸಿ.
                """.trimIndent()

            q.contains("pregnant") || q.contains("ಗರ್ಭ") ->
                """
ಗರ್ಭಿಣಿ ಪ್ರಾಣಿಗಳಿಗೆ:
• ಉತ್ತಮ ಆಹಾರ ಮತ್ತು ವಿಶ್ರಾಂತಿ ಅಗತ್ಯ.
• ಸ್ವಚ್ಛ ಮತ್ತು ಸುರಕ್ಷಿತ ಸ್ಥಳದಲ್ಲಿ ಇರಿಸಿ.
• ನಿಯಮಿತ ತಪಾಸಣೆ ಮಾಡಿಸಿ.
• ಹೆರಿಗೆ ಸಮಯದಲ್ಲಿ ಪಶುವೈದ್ಯರ ಸಹಾಯ ಪಡೆಯಿರಿ.
                """.trimIndent()

            q.contains("wound") || q.contains("injury") || q.contains("ಗಾಯ") ->
                """
ಗಾಯ ಇದ್ದರೆ:
• ಗಾಯವನ್ನು ಸ್ವಚ್ಛ ನೀರಿನಿಂದ ತೊಳೆಯಿರಿ.
• ಮಣ್ಣು ಮತ್ತು ಕಸದಿಂದ ದೂರ ಇಡಿ.
• ರಕ್ತಸ್ರಾವ ಅಥವಾ ಊತ ಇದ್ದರೆ ವೈದ್ಯರನ್ನು ಸಂಪರ್ಕಿಸಿ.
• ಸೋಂಕು ತಡೆಯಲು ಸ್ವಚ್ಛತೆ ಮುಖ್ಯ.
                """.trimIndent()

            q.contains("goat") || q.contains("ಮೇಕೆ") ->
                """
ಮೇಕೆ ಸಾಕಾಣಿಕೆಯಲ್ಲಿ:
• ಒಣ ಮತ್ತು ಸ್ವಚ್ಛ ಶೆಡ್ ಇರಲಿ.
• ನಿಯಮಿತ ಲಸಿಕೆ ಹಾಕಿಸಿ.
• ಹುಳು ನಿವಾರಣೆ ಸಮಯಕ್ಕೆ ಮಾಡಿ.
• ಕೆಮ್ಮು, ಜ್ವರ, ಭೇದಿ ಕಂಡರೆ ತಕ್ಷಣ ಗಮನಿಸಿ.
                """.trimIndent()

            q.contains("sheep") || q.contains("ಕುರಿ") ->
                """
ಕುರಿ ಆರೋಗ್ಯ ಕಾಪಾಡಲು:
• ಸ್ವಚ್ಛ ಮೇವು ಮತ್ತು ನೀರು ನೀಡಿ.
• ನಿಯಮಿತ ಹುಳು ನಿವಾರಣೆ ಮಾಡಿ.
• ಅಸ್ವಸ್ಥ ಕುರಿಯನ್ನು ಬೇರ್ಪಡಿಸಿ.
• ಲಸಿಕೆ ವೇಳಾಪಟ್ಟಿಯನ್ನು ಪಾಲಿಸಿ.
                """.trimIndent()

            else ->
                """
ಪ್ರಾಣಿಗಳ ಉತ್ತಮ ಆರೋಗ್ಯಕ್ಕಾಗಿ:
• ಸಮಯಕ್ಕೆ ಲಸಿಕೆ ಹಾಕಿಸಿ.
• ಶುದ್ಧ ನೀರು ನೀಡಿ.
• ಪೌಷ್ಟಿಕ ಆಹಾರ ನೀಡಿ.
• ಶೆಡ್ ಸ್ವಚ್ಛವಾಗಿರಲಿ.
• ಅಸ್ವಸ್ಥ ಲಕ್ಷಣ ಕಂಡರೆ ಪಶುವೈದ್ಯರನ್ನು ಸಂಪರ್ಕಿಸಿ.

Grama-Vaxi ರೈತರಿಗೆ ಪಶು ಆರೋಗ್ಯ ಮಾಹಿತಿ ಮತ್ತು ಲಸಿಕೆ ಜ್ಞಾಪನೆ ನೀಡಲು ಸಹಾಯ ಮಾಡುತ್ತದೆ.
                """.trimIndent()
        }
    } else {
        when {
            q.contains("fever") ->
                """
If the animal has fever:
• Keep the animal in a cool and clean place.
• Provide clean drinking water.
• Give soft and healthy feed.
• Fever may be caused by infection or seasonal disease.
• Contact a veterinary doctor if fever continues.
                """.trimIndent()

            q.contains("vaccine") || q.contains("vaccination") ->
                """
Vaccination is very important for livestock health:
• Vaccinate animals on time.
• Maintain vaccine records.
• Common vaccines include FMD, HS and BQ.
• Vaccination helps prevent disease outbreaks.
• Follow veterinary doctor guidance.
                """.trimIndent()

            q.contains("cough") ->
                """
If the animal has cough:
• Keep it away from dust and cold air.
• Provide clean water.
• Keep the shed ventilated.
• Contact a vet if breathing problem is noticed.
                """.trimIndent()

            q.contains("milk") ->
                """
Milk production may decrease due to:
• Poor nutrition
• Fever or infection
• Stress
• Lack of water
• Mineral deficiency

Suggestions:
• Provide balanced feed.
• Give green fodder.
• Give mineral mixture.
• Maintain clean cattle shed.
                """.trimIndent()

            q.contains("diarrhea") || q.contains("loose") ->
                """
For diarrhea or loose motion:
• Give enough clean water.
• Prevent dehydration.
• Avoid spoiled feed.
• Keep the shed clean.
• Contact vet if diarrhea continues or blood appears.
                """.trimIndent()

            q.contains("pregnant") ->
                """
Pregnant animals require:
• Nutritious feed
• Clean drinking water
• Proper rest
• Regular veterinary checkup

Avoid stress and heavy work during pregnancy.
                """.trimIndent()

            q.contains("wound") || q.contains("injury") ->
                """
If the animal has wound or injury:
• Clean the wound with clean water.
• Keep flies and dirt away.
• Do not apply harmful chemicals.
• Contact vet for deep wounds or swelling.
                """.trimIndent()

            q.contains("goat") ->
                """
Goat farming tips:
• Maintain dry and clean shelter.
• Provide vaccination regularly.
• Do deworming on time.
• Monitor cough, fever and weakness.
                """.trimIndent()

            q.contains("sheep") ->
                """
Sheep care suggestions:
• Provide good grazing and clean water.
• Perform regular deworming.
• Keep infected sheep separate.
• Follow vaccination schedule.
                """.trimIndent()


            else ->
                """
For good livestock health:
• Provide clean water.
• Give nutritious feed.
• Maintain clean shelter.
• Vaccinate animals regularly.
• Monitor animal health daily.

Grama-Vaxi helps farmers with livestock healthcare awareness, vaccination reminders and animal health guidance.
                """.trimIndent()
        }
    }
}
