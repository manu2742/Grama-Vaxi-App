package com.example.gramavaxi.navigation

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.gramavaxi.screens.LoginScreen
import com.example.gramavaxi.screens.HomeScreen
import com.example.gramavaxi.screens.RegisterAnimal
import com.example.gramavaxi.screens.CampAlert
import com.example.gramavaxi.screens.DiseaseAlert
import com.example.gramavaxi.screens.VaccineCalendar
import com.example.gramavaxi.screens.AiSuggestion
import com.example.gramavaxi.screens.AnalyticsScreen
import com.example.gramavaxi.screens.PdfReport

@SuppressLint("NewApi")
@Composable
fun NavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(navController)
        }

        composable("home") {
            HomeScreen(navController)
        }

        composable("register") {
            RegisterAnimal(navController)
        }

        composable("camp") {
            CampAlert(navController)
        }

        composable("disease") {
            DiseaseAlert(navController)
        }

        composable("calendar") {
            VaccineCalendar(navController)
        }

        composable("ai") {
            AiSuggestion(navController)
        }

        composable("analytics") {
            AnalyticsScreen(navController)
        }

        composable("pdf") {
            PdfReport(navController)
        }
    }
}