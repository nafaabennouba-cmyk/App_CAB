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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// Définition de la palette de couleurs "Medical Tech"
val MedicalBg = Color(0xFFF8FAFC)
val MedicalSurface = Color(0xFFFFFFFF)
val MedicalPrimary = Color(0xFF0EA5E9)
val MedicalPrimaryDark = Color(0xFF0284C7)
val MedicalInk = Color(0xFF1E293B)
val MedicalMuted = Color(0xFF64748B)

@Composable
fun HomeScreen(navController: NavController) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState) // 📜 Permet de faire défiler si l'écran est petit et évite de masquer les boutons
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {

            // 1. HEADER (Bonjour + Cloche)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Bonjour,",
                        fontSize = 13.sp,
                        color = MedicalMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Pharmacie App_CAB",
                        fontSize = 22.sp,
                        color = MedicalInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MedicalSurface)
                        .clickable { navController.navigate("stocks") }
                        .padding(9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Alertes",
                        tint = Color(0xFF334155),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // 2. HERO BUTTON (Scanner)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(MedicalPrimary, MedicalPrimaryDark)
                        )
                    )
                    .clickable { navController.navigate("scan") }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFFFFFF).copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Scan Icon",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Scanner un code-barres",
                        fontSize = 16.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Identification instantanée d'un médicament",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. STATS (Les deux boutons/cartes qui avaient disparu)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(), // S'assure que la ligne prend juste la hauteur nécessaire
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Carte 1 : Consulter l'état des Stocks
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { navController.navigate("stocks") },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE0F2FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Stock",
                                tint = Color(0xFF0369A1),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Voir Tout", fontSize = 18.sp, color = MedicalInk, fontWeight = FontWeight.ExtraBold)
                        Text(text = "Articles en stock", fontSize = 11.sp, color = MedicalMuted, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Carte 2 : Alertes Critiques
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { navController.navigate("stocks") },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFEE2E2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Alertes Rupture",
                                tint = Color(0xFFB91C1C),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Alertes", fontSize = 18.sp, color = MedicalInk, fontWeight = FontWeight.ExtraBold)
                        Text(text = "Articles en rupture", fontSize = 11.sp, color = MedicalMuted, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. TITRE : Dernières actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dernières actions",
                    fontSize = 15.sp,
                    color = MedicalInk,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Tout voir",
                    fontSize = 13.sp,
                    color = MedicalPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { navController.navigate("history") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Zone d'activité (Hauteur fixe pour éviter de pousser le reste hors de l'écran)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MedicalSurface)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Prêt pour l'activité en temps réel ⚡",
                    color = MedicalMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}