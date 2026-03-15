package com.example.kidiv1

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

@Composable
fun KidiDashboard(onProfileClick: () -> Unit = {}) {
    var heartRate by remember { mutableStateOf("--") }
    var temperature by remember { mutableStateOf("--") }
    var latitude by remember { mutableStateOf("0.0") }
    var longitude by remember { mutableStateOf("0.0") }
    var statusText by remember { mutableStateOf("Sincronizando...") }

    val user = FirebaseAuth.getInstance().currentUser
    
    LaunchedEffect(user?.uid) {
        if (user != null) {
            val database = FirebaseDatabase.getInstance().getReference("usuarios/${user.uid}/registros/ultimo")
            
            database.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val dataNode = if (snapshot.hasChild("heartRate") || snapshot.hasChild("temperature")) {
                        snapshot
                    } else {
                        snapshot.children.lastOrNull() ?: snapshot
                    }

                    heartRate = dataNode.child("heartRate").value?.toString() ?: "--"
                    val tempValue = dataNode.child("temperature").value ?: dataNode.child("temperatura").value
                    temperature = tempValue?.toString() ?: "--"
                    
                    // Obtener ubicación
                    latitude = dataNode.child("lat").value?.toString() ?: "19.4326"
                    longitude = dataNode.child("lng").value?.toString() ?: "-99.1332"
                    
                    statusText = if (heartRate == "--") "Esperando datos..." else "Sistema Normal"
                }

                override fun onCancelled(error: DatabaseError) {
                    statusText = "Error de conexión"
                }
            })
        }
    }

    Scaffold(
        bottomBar = { BottomNavigationBar() }
    ) { paddingValues ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            color = Color(0xFFF8F9FA)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                item { TopHeader(onProfileClick) }
                item { ConnectionStatusBar() }
                
                // Ubicación en Tiempo Real
                item { RealTimeLocationCard(latitude, longitude) }

                item { OverallStatusCard(statusText) }
                item { VitalSignsGrid(heartRate, temperature) }
                item { DailyActivityCard() }
                item { HealthTipCard() }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun RealTimeLocationCard(lat: String, lng: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "UBICACIÓN EN TIEMPO REAL",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5C6B89)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF64B5F6)))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "GPS Live", fontSize = 12.sp, color = Color(0xFF64B5F6), fontWeight = FontWeight.Bold)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().height(220.dp),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF1E6D8)) // Color arena/cancha
            ) {
                // Dibujo de la Cancha (Cuadrícula y Círculo)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gridStep = size.width / 8
                    // Líneas verticales
                    for (i in 0..8) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.3f),
                            start = Offset(i * gridStep, 0f),
                            end = Offset(i * gridStep, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    // Líneas horizontales
                    for (i in 0..5) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.3f),
                            start = Offset(0f, i * (size.height / 5)),
                            end = Offset(size.width, i * (size.height / 5)),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    // Círculo Central
                    drawCircle(
                        color = Color.White.copy(alpha = 0.4f),
                        radius = 40.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Marcador del Atleta (Simulado en una posición basada en los datos)
                // Aquí podrías mapear lat/lng reales a coordenadas X/Y de la Box
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 40.dp, y = (-10).dp), // Offset de ejemplo
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E88E5))
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = "IKER GRABIEL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                // Coordenadas abajo a la izquierda
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "$lat° N, ${lng.replace("-","")}° W",
                        color = Color.White,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun VitalSignsGrid(heartRate: String, temperature: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        VitalSignCard(
            modifier = Modifier.weight(1f),
            label = "Ritmo Cardíaco",
            value = heartRate,
            unit = "LPM",
            status = "-2% del promedio",
            statusColor = Color(0xFFE57373),
            icon = "❤️"
        )
        Spacer(modifier = Modifier.width(16.dp))
        VitalSignCard(
            modifier = Modifier.weight(1f),
            label = "Temp. Corporal",
            value = temperature,
            unit = "°C",
            status = "Estable",
            statusColor = Color(0xFF81C784),
            icon = "🌡️"
        )
    }
}

@Composable
fun TopHeader(onProfileClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE3F2FD)).clickable { onProfileClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = "Perfil", tint = Color(0xFF1976D2))
        }
        Text(text = "Panel KIDI", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3142))
        IconButton(onClick = { }) {
            Icon(Icons.Outlined.Notifications, contentDescription = "Notificaciones", tint = Color(0xFF2D3142))
        }
    }
}

@Composable
fun ConnectionStatusBar() {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = Color.White, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "KIDI Band v2 Conectado", fontSize = 13.sp, color = Color(0xFF666666))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "84%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3142))
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF666666), modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun OverallStatusCard(status: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(text = "Estado General", fontSize = 14.sp, color = Color(0xFF9EA3AE))
                    Text(text = status, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3142))
                }
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF4CAF50))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = Color(0xFFF0F7FF)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF1E88E5), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Los datos se están actualizando en tiempo real desde tu dispositivo KIDI.",
                        fontSize = 13.sp, color = Color(0xFF455A64), lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun VitalSignCard(modifier: Modifier, label: String, value: String, unit: String, status: String, statusColor: Color, icon: String) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = label, fontSize = 13.sp, color = Color(0xFF9EA3AE))
                Text(text = icon, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3142))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = unit, fontSize = 12.sp, color = Color(0xFF9EA3AE), modifier = Modifier.padding(bottom = 4.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = status, fontSize = 12.sp, color = statusColor, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun DailyActivityCard() {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(text = "Actividad Diaria", fontSize = 14.sp, color = Color(0xFF9EA3AE))
                    Text(text = "8,432 pasos", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3142))
                }
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFE3F2FD), modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(text = "84% de la meta", fontSize = 11.sp, color = Color(0xFF1E88E5), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            ActivityGraph()
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("8am", "12pm", "4pm", "8pm").forEach { time -> Text(text = time, fontSize = 11.sp, color = Color(0xFFB0B3B8)) }
            }
        }
    }
}

@Composable
fun ActivityGraph() {
    Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        val path = Path().apply {
            moveTo(0f, size.height * 0.7f)
            cubicTo(size.width * 0.15f, size.height * 0.2f, size.width * 0.25f, size.height * 0.9f, size.width * 0.4f, size.height * 0.5f)
            cubicTo(size.width * 0.55f, size.height * 0.1f, size.width * 0.75f, size.height * 0.8f, size.width * 0.9f, size.height * 0.2f)
            lineTo(size.width, size.height * 0.4f)
        }
        drawPath(path = path, brush = Brush.verticalGradient(colors = listOf(Color(0xFF1E88E5), Color(0x001E88E5))), style = Stroke(width = 3.dp.toPx()))
    }
}

@Composable
fun HealthTipCard() {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E88E5))) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "CONSEJO DE SALUD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "¡Es un buen momento para jugar al aire libre! Los niveles de vitamina D son óptimos ahora.", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Medium)
            }
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
fun BottomNavigationBar() {
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        NavigationBarItem(selected = true, onClick = { }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("INICIO") })
        NavigationBarItem(selected = false, onClick = { }, icon = { Icon(Icons.Default.Star, null) }, label = { Text("PROGRESO") })
        NavigationBarItem(selected = false, onClick = { }, icon = { Icon(Icons.Default.DateRange, null) }, label = { Text("PLAN") })
        NavigationBarItem(selected = false, onClick = { }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("PERFIL") })
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewKidiDashboard() {
    KidiDashboard()
}
