package com.example.app_cab

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class NavItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val central: Boolean = false
)

private val PrimaryColor = Color(0xFF0EA5E9)
private val MutedColor = Color(0xFF94A3B8)
private val SurfaceColor = Color(0xFFFFFFFF)
private val BorderColor = Color(0xFFE7ECF3)

@Composable
fun BottomNav(
    active: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        NavItem("home", "Accueil", Icons.Default.Home),
        NavItem("stock", "Stock", Icons.Default.Inventory2), // Remplacé ici pour éviter le rouge
        NavItem("scan", "", Icons.Default.QrCodeScanner, central = true),
        NavItem("history", "Historique", Icons.Default.History),
        NavItem("alerts", "Alertes", Icons.Default.TrendingUp)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(SurfaceColor)
            .border(width = 1.dp, color = BorderColor)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                if (item.central) {
                    Spacer(modifier = Modifier.width(56.dp))
                } else {
                    val isActive = active == item.key
                    val color = if (isActive) PrimaryColor else MutedColor

                    IconButton(
                        onClick = { onNavigate(item.key) },
                        modifier = Modifier.size(56.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally, // Utilise CenterHorizontally ici
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = color,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
                        }
                    }
                }
            }
        }

        // Bouton central "Scan" surélevé[cite: 1]
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-22).dp)
        ) {
            FloatingActionButton(
                onClick = { onNavigate("scan") },
                containerColor = PrimaryColor,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .size(56.dp)
                    .border(4.dp, SurfaceColor, CircleShape),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scanner",
                    modifier = Modifier.size(23.dp)
                )
            }
        }
    }
}