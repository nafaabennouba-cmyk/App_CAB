package com.example.app_cab

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

val MedicalBg = Color(0xFFF8FAFC)
val MedicalSurface = Color(0xFFFFFFFF)
val MedicalPrimary = Color(0xFF0EA5E9)
val MedicalPrimaryDark = Color(0xFF0284C7)
val MedicalInk = Color(0xFF1E293B)
val MedicalMuted = Color(0xFF64748B)

@Composable
fun HomeScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    val apiService = ApiService.create()
    val scope = rememberCoroutineScope()

    var totalArticlesCount by remember { mutableStateOf("...") }
    var alertesCount by remember { mutableStateOf("...") }
    var recentHistory by remember { mutableStateOf<List<HistoryItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                // 1. Récupération des articles pour les stats (Total et Rupture)
                val productResponse = apiService.getProducts()
                if (productResponse.success) {
                    val products = productResponse.products
                    totalArticlesCount = products.size.toString()
                    val lowStock = products.count { it.quantite < 30 }
                    alertesCount = lowStock.toString()
                }

                // 2. Récupération de l'historique des scans pour les dernières actions
                val historyResponse = apiService.getScanHistory()
                if (historyResponse.success) {
                    recentHistory = historyResponse.history.take(3)
                }
            } catch (e: Exception) {
                totalArticlesCount = "0"
                alertesCount = "0"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {

            // 1. HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Bonjour,", fontSize = 13.sp, color = MedicalMuted, fontWeight = FontWeight.SemiBold)
                    Text(text = "Pharmacie App_CAB", fontSize = 22.sp, color = MedicalInk, fontWeight = FontWeight.ExtraBold)
                }

                // Cloche de notification avec badge dynamique
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MedicalSurface)
                        .clickable { navController.navigate("alerts") }
                        .padding(9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Alertes",
                        tint = Color(0xFF334155),
                        modifier = Modifier.size(22.dp)
                    )

                    // Badge rouge de notification
                    if (alertesCount != "..." && alertesCount != "0") {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(Color(0xFFB91C1C)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = alertesCount,
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 2. HERO BUTTON (Scanner)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(colors = listOf(MedicalPrimary, MedicalPrimaryDark)))
                    .clickable { navController.navigate("scan") }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Scanner un code-barres", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text(text = "Identification instantanée d'un médicament", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f), fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. STATS (Chiffres dynamiques)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Articles en stock
                Card(
                    modifier = Modifier.weight(1f).clickable { navController.navigate("product_list") },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE0F2FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.List, contentDescription = null, tint = Color(0xFF0369A1), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = totalArticlesCount, fontSize = 18.sp, color = MedicalInk, fontWeight = FontWeight.ExtraBold)
                        Text(text = "Articles en stock", fontSize = 11.sp, color = MedicalMuted, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Alertes Rupture
                Card(
                    modifier = Modifier.weight(1f).clickable { navController.navigate("alerts") },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFEE2E2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color(0xFFB91C1C), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = alertesCount, fontSize = 18.sp, color = Color(0xFFB91C1C), fontWeight = FontWeight.ExtraBold)
                        Text(text = "Alerte de rupture", fontSize = 11.sp, color = MedicalMuted, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            // 4. SECTION DERNIÈRES ACTIONS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Dernières actions", fontSize = 15.sp, color = MedicalInk, fontWeight = FontWeight.ExtraBold)
                Text(
                    text = "Tout voir",
                    fontSize = 13.sp,
                    color = MedicalPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { navController.navigate("history") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (recentHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MedicalSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Aucune action récente", color = MedicalMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentHistory.forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = item.action_type ?: "Action", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MedicalInk)
                                    Text(text = item.description ?: "", fontSize = 12.sp, color = MedicalMuted)
                                }
                                Text(
                                    text = item.date_action ?: "",
                                    fontSize = 11.sp,
                                    color = Color.Red,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}