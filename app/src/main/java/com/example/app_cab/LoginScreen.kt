package com.example.app_cab

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.luffy),
            contentDescription = "luffy",
            modifier = Modifier.size(200.dp)
        )

        Text(text = "Gestion de Stock", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(24.dp))

        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Identifiant") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    try {
                        val apiService = ApiService.create()
                        val response = apiService.login(LoginRequest(username, password))

                        if (response.success) {
                            Toast.makeText(context, "Bienvenue !", Toast.LENGTH_SHORT).show()

                            // 1. Stocker l'ID réel renvoyé par le serveur
                            // (Remplace 'response.userId' par le nom exact du champ dans ta classe de réponse Kotlin)
                            currentUserId = response.user_id ?: 1

                            // 2. Récupérer le rôle renvoyé par le serveur (par défaut "user" si vide)
                            val role = response.role ?: "user"

                            // 3. Mettre à jour le rôle global
                            currentUserRole = role

                            // 4. Rediriger selon le rôle
                            if (role == "admin") {
                                navController.navigate("admin_home_screen") {
                                    popUpTo("login_screen") { inclusive = true }
                                }
                            } else {
                                navController.navigate("user_home_screen") {
                                    popUpTo("login_screen") { inclusive = true }
                                }
                            }

                        } else {
                            Toast.makeText(context, response.message, Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Log.e("API_ERROR", "Erreur : ${e.message}")
                        Toast.makeText(context, "Erreur de connexion au serveur", Toast.LENGTH_LONG).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Se connecter")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Forgot password?",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                Log.i("Navigation", "Clic sur mot de passe oublié")
            }
        )
    }
}