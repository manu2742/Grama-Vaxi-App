package com.example.gramavaxi.screens

import android.R.attr.phoneNumber
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.gramavaxi.R

@Composable
fun LoginScreen(navController: NavController) {

    val context = LocalContext.current
    val pref = context.getSharedPreferences("GramaVaxiUser", Context.MODE_PRIVATE)

    var isSignUp by remember { mutableStateOf(false) }
    var isKannada by remember { mutableStateOf(false) }

    var farmerName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    var showForgot by remember { mutableStateOf(false) }
    var resetMobile by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("") }
    var enteredOtp by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }

    val savedName = pref.getString("name", "") ?: ""

    var farmerPhoto by remember {
        mutableStateOf<Uri?>(
            pref.getString("photoUri", null)?.let { Uri.parse(it) }
        )
    }
    val sharedPref =
        context.getSharedPreferences("GramaVaxi", Context.MODE_PRIVATE)

    sharedPref.edit()
        .putString("farmer_mobile", phoneNumber.toString())
        .apply()

    val photoLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                farmerPhoto = uri

                pref.edit()
                    .putString("photoUri", uri.toString())
                    .apply()
            }
        }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.logimage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.45f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (isKannada) "ಗ್ರಾಮ-ವ್ಯಾಕ್ಸಿ" else "Grama-Vaxi",
                fontSize = 34.sp,
                color = Color(0xFF087A2E)
            )

            Text(
                text = if (isKannada) "ಪಶು ಆರೋಗ್ಯ ಎಚ್ಚರಿಕೆ ಅಪ್ಲಿಕೇಶನ್"
                else "Livestock Health Alert App",
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .size(115.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEAF7ED))
                    .clickable {
                        if (isSignUp) {
                            photoLauncher.launch(arrayOf("image/*"))
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (farmerPhoto != null) {
                    Image(
                        painter = rememberAsyncImagePainter(farmerPhoto),
                        contentDescription = "Farmer Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text("👨‍🌾", fontSize = 52.sp)
                }
            }

            if (!isSignUp && savedName.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isKannada) "ಸ್ವಾಗತ, $savedName 👋" else "Welcome, $savedName 👋",
                    fontSize = 17.sp,
                    color = Color(0xFF087A2E)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Text(
                        text = if (isSignUp) "Create Account" else "Sign In",
                        fontSize = 24.sp,
                        color = Color(0xFF087A2E)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isSignUp) {
                        OutlinedTextField(
                            value = farmerName,
                            onValueChange = { farmerName = it },
                            label = { Text("Username") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        label = { Text("Mobile Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    if (!isSignUp) {
                        TextButton(
                            onClick = {
                                showForgot = true
                                message = ""
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Forgot Password?", color = Color(0xFF087A2E))
                        }
                    }

                    Button(
                        onClick = {
                            if (isSignUp) {
                                if (farmerName.isBlank() || mobile.isBlank() || password.isBlank()) {
                                    message = "Please enter username, mobile number and password"
                                } else {
                                    pref.edit()
                                        .putString("name", farmerName)
                                        .putString("mobile", mobile)
                                        .putString("password", password)
                                        .putString("photoUri", farmerPhoto?.toString())
                                        .putBoolean("accountCreated", true)
                                        .apply()

                                    message = "Account created successfully. Please login now."
                                    isSignUp = false
                                    farmerName = ""
                                    mobile = ""
                                    password = ""
                                }
                            } else {
                                val savedMobile = pref.getString("mobile", "")
                                val savedPassword = pref.getString("password", "")
                                val accountCreated = pref.getBoolean("accountCreated", false)

                                if (!accountCreated) {
                                    message = "Please create account first"
                                } else if (mobile == savedMobile && password == savedPassword) {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                } else {
                                    message = "Wrong mobile number or password"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(Color(0xFF087A2E)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (isSignUp) "Sign Up" else "Login", fontSize = 17.sp)
                    }

                    if (message.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = message,
                            color = if (message.contains("successfully") || message.contains("OTP"))
                                Color(0xFF087A2E) else Color.Red,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TextButton(
                        onClick = {
                            isSignUp = !isSignUp
                            message = ""
                            farmerName = ""
                            mobile = ""
                            password = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isSignUp) "Already have account? Sign In"
                            else "New User? Create Account",
                            color = Color(0xFF087A2E)
                        )
                    }

                    OutlinedButton(
                        onClick = { isKannada = !isKannada },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (isKannada) "Switch to English" else "ಕನ್ನಡಕ್ಕೆ ಬದಲಿಸಿ")
                    }
                }
            }
        }

        if (showForgot) {
            AlertDialog(
                onDismissRequest = {
                    showForgot = false
                    otpSent = false
                },
                title = { Text("Reset Password using OTP") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = resetMobile,
                            onValueChange = { resetMobile = it },
                            label = { Text("Registered Mobile Number") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (otpSent) {
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = enteredOtp,
                                onValueChange = { enteredOtp = it },
                                label = { Text("Enter OTP") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("New Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val savedMobile = pref.getString("mobile", "")

                            if (!otpSent) {
                                if (resetMobile == savedMobile && resetMobile.isNotBlank()) {
                                    generatedOtp = (1000..9999).random().toString()
                                    otpSent = true
                                    message = "OTP Sent: $generatedOtp"
                                } else {
                                    message = "Mobile number not registered"
                                }
                            } else {
                                if (enteredOtp == generatedOtp && newPassword.isNotBlank()) {
                                    pref.edit().putString("password", newPassword).apply()

                                    showForgot = false
                                    otpSent = false
                                    resetMobile = ""
                                    enteredOtp = ""
                                    newPassword = ""
                                    password = ""
                                    message = "Password reset successfully"
                                } else {
                                    message = "Invalid OTP or empty password"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(Color(0xFF087A2E))
                    ) {
                        Text(if (!otpSent) "Send OTP" else "Reset Password")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showForgot = false
                            otpSent = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}