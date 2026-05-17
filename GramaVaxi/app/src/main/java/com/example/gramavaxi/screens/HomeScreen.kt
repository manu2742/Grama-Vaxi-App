package com.example.gramavaxi.screens

import android.content.Context
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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

data class HomeCardItem(
    val title: String,
    val desc: String,
    val route: String
)

data class SummaryCardItem(
    val title: String,
    val value: String,
    val image: Int
)

@Composable
fun HomeScreen(navController: NavController) {

    val context = LocalContext.current
    val pref = context.getSharedPreferences("GramaVaxiUser", Context.MODE_PRIVATE)

    val savedName = pref.getString("name", "Farmer") ?: "Farmer"
    val savedPhoto = pref.getString("photoUri", "") ?: ""
    val photoUri: Uri? = if (savedPhoto.isNotEmpty()) Uri.parse(savedPhoto) else null

    var showMenu by remember { mutableStateOf(false) }

    var isKannada by remember {
        mutableStateOf(pref.getBoolean("isKannada", false))
    }

    var refreshKey by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        refreshKey++
    }

    val historyString = remember(refreshKey) {
        pref.getString("animal_history", "[]") ?: "[]"
    }

    val historyArray = JSONArray(historyString)

    val totalAnimals = historyArray.length()

    var upcomingVaccines = 0
    var completedVaccines = 0

    for (i in 0 until historyArray.length()) {

        val obj = historyArray.getJSONObject(i)

        if (obj.optString("nextDate").isNotBlank()) {
            upcomingVaccines++
        }

        if (obj.optString("lastDate").isNotBlank()) {
            completedVaccines++
        }
    }

    val green = Color(0xFF087A2E)

    val infiniteTransition = rememberInfiniteTransition(label = "BackgroundAnimation")

    val bgScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BackgroundScale"
    )

    val summaryItems = listOf(
        SummaryCardItem(
            title = if (isKannada) "ಒಟ್ಟು ಪ್ರಾಣಿಗಳು" else "Total Animals",
            value = totalAnimals.toString(),
            image = R.drawable.animal_ledger
        ),
        SummaryCardItem(
            title = if (isKannada) "ಮುಂಬರುವ ಲಸಿಕೆಗಳು" else "Upcoming Vaccines",
            value = upcomingVaccines.toString(),
            image = R.drawable.vaccine_calendar
        ),
        SummaryCardItem(
            title = if (isKannada) "ಪೂರ್ಣಗೊಂಡ ಲಸಿಕೆ ದಾಖಲೆಗಳು" else "Completed Vaccination Records",
            value = completedVaccines.toString(),
            image = R.drawable.pdf_report
        )
    )

    val items = listOf(
        HomeCardItem(
            title = if (isKannada) "ಪ್ರಾಣಿ ದಾಖಲೆ" else "Animal Ledger",
            desc = if (isKannada) "ಪ್ರಾಣಿಗಳ ವಿವರ ಸೇರಿಸಿ" else "Register animals with photo, breed, age and place",
            route = "register"
        ),
        HomeCardItem(
            title = if (isKannada) "ಕ್ಯಾಂಪ್ ಎಚ್ಚರಿಕೆ" else "Camp Alert",
            desc = if (isKannada) "ತಿಂಗಳ ಪಶು ವೈದ್ಯಕೀಯ ಕ್ಯಾಂಪ್" else "Monthly camp place and share by SMS",
            route = "camp"
        ),
        HomeCardItem(
            title = if (isKannada) "ರೋಗ ಎಚ್ಚರಿಕೆ" else "Disease Alert",
            desc = if (isKannada) "ಅನಾರೋಗ್ಯ ಪ್ರಾಣಿ ವರದಿ ಮಾಡಿ" else "Report sick animal to local vet",
            route = "disease"
        ),
        HomeCardItem(
            title = if (isKannada) "ಲಸಿಕೆ ಕ್ಯಾಲೆಂಡರ್" else "Vaccine Calendar",
            desc = if (isKannada) "ಮುಂದಿನ ಲಸಿಕೆ ದಿನಾಂಕ" else "Automatically generate next shot dates",
            route = "calendar"
        ),
        HomeCardItem(
            title = if (isKannada) "AI ಸಲಹೆ" else "AI Suggestion",
            desc = if (isKannada) "ಪಶು ಆರೋಗ್ಯ ಸಲಹೆ" else "Get animal health suggestion",
            route = "ai"
        ),
        HomeCardItem(
            title = if (isKannada) "PDF ವರದಿ" else "PDF Report",
            desc = if (isKannada) "ಪಶು ಇತಿಹಾಸ PDF" else "View animal history and download PDF",
            route = "pdf"
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgScale),
            contentScale = ContentScale.Crop,
            alpha = 0.22f
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.72f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 34.dp, bottom = 20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {

                Column {
                    Text(
                        text = "Grama-Vaxi",
                        fontSize = 30.sp,
                        color = green,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (isKannada) "ಸ್ವಾಗತ, $savedName 👋" else "Welcome, $savedName 👋",
                        fontSize = 16.sp,
                        color = Color.DarkGray
                    )

                    Text(
                        text = if (isKannada) "ರೈತ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್" else "Farmer Dashboard",
                        fontSize = 15.sp,
                        color = Color.DarkGray
                    )
                }

                Box {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9))
                            .clickable { showMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(model = photoUri),
                                contentDescription = "Profile",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.logo),
                                contentDescription = "Cow Logo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(savedName) },
                            onClick = { showMenu = false }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(if (isKannada) "English" else "ಕನ್ನಡ")
                            },
                            onClick = {
                                isKannada = !isKannada
                                pref.edit().putBoolean("isKannada", isKannada).apply()
                                showMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(if (isKannada) "ಲಾಗ್ ಔಟ್" else "Logout")
                            },
                            onClick = {
                                showMenu = false
                                navController.navigate("login") {
                                    popUpTo("home") {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isKannada) "ಆರೋಗ್ಯ ಸಾರಾಂಶ" else "Health Summary",
                fontSize = 20.sp,
                color = green,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            SummaryCard(summaryItems[0])
            Spacer(modifier = Modifier.height(12.dp))

            SummaryCard(summaryItems[1])
            Spacer(modifier = Modifier.height(12.dp))

            SummaryCard(summaryItems[2])
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DashboardCard(items[0], navController, Modifier.weight(1f))
                DashboardCard(items[1], navController, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DashboardCard(items[2], navController, Modifier.weight(1f))
                DashboardCard(items[3], navController, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DashboardCard(items[4], navController, Modifier.weight(1f))
                DashboardCard(items[5], navController, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun SummaryCard(item: SummaryCardItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(105.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.96f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            Image(
                painter = painterResource(id = item.image),
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.18f
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = item.title,
                        fontSize = 17.sp,
                        color = Color(0xFF087A2E),
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = item.value,
                        fontSize = 32.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Image(
                    painter = painterResource(id = item.image),
                    contentDescription = item.title,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

@Composable
fun DashboardCard(
    item: HomeCardItem,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val green = Color(0xFF087A2E)

    val cardImage = when (item.route) {
        "register" -> R.drawable.animal_ledger
        "camp" -> R.drawable.camp_alert
        "disease" -> R.drawable.disease_alert
        "calendar" -> R.drawable.vaccine_calendar
        "ai" -> R.drawable.ai_suggestion
        "pdf" -> R.drawable.pdf_report
        else -> R.drawable.home_bg
    }

    Card(
        modifier = modifier
            .height(190.dp)
            .clickable {
                navController.navigate(item.route)
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.96f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Image(
                painter = painterResource(id = cardImage),
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
                contentScale = ContentScale.Fit
            )

            Column {
                Text(
                    text = item.title,
                    fontSize = 17.sp,
                    color = green,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = item.desc,
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    lineHeight = 14.sp
                )
            }
        }
    }
}