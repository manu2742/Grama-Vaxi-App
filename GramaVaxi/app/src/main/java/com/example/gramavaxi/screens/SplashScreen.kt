package com.example.gramavaxi.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(Unit) {
        delay(2000)
        navController.navigate("login") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF7ED)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🐐➕", fontSize = 70.sp)
            Text("Grama-Vaxi", fontSize = 34.sp, color = Color(0xFF087A2E))
            Text("Digital Livestock Health Alert System", fontSize = 16.sp)
            Spacer(modifier = Modifier.height(40.dp))
            CircularProgressIndicator(color = Color(0xFF087A2E))
            Text("Loading...", fontSize = 14.sp)
        }
    }
}