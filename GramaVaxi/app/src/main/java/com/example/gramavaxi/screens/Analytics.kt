package com.example.gramavaxi.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import androidx.navigation.NavController

@Composable
fun AnalyticsScreen(navController: NavController) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("← Analytics", fontSize = 22.sp, color = Color(0xFF087A2E))

        Spacer(modifier = Modifier.height(20.dp))

        Row {
            StatusBox("Vaccinated", "18", Modifier.weight(1f))
            StatusBox("Pending", "7", Modifier.weight(1f))
            StatusBox("Diseased", "2", Modifier.weight(1f))
            StatusBox("Healthy", "16", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text("Vaccination Overview", fontSize = 20.sp, color = Color(0xFF087A2E))
        Text("📊 Jan 12 | Feb 17 | Mar 13 | Apr 16 | May 18 | Jun 18", fontSize = 16.sp)

        Spacer(modifier = Modifier.height(25.dp))

        Text("Disease Reports", fontSize = 20.sp, color = Color(0xFF087A2E))
        Text("🔴 Fever - 50%")
        Text("🟠 Infection - 30%")
        Text("🔵 Weakness - 20%")
    }
}

@Composable
fun StatusBox(title: String, value: String, modifier: Modifier) {
    Card(modifier = modifier.padding(4.dp)) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, fontSize = 12.sp)
            Text(value, fontSize = 22.sp, color = Color(0xFF087A2E))
        }
    }
}