package com.example.kidiv1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen() {

    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000) // 2 segundos
        showSplash = false

    }

    if (showSplash) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFA89A7),
                            Color(0xFFFA89A7)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "KIDI",
                fontSize = 40.sp,
                color = Color.White
            )
        }
    } else {
        //LoginScreen() // siguiente pantalla
    }
}