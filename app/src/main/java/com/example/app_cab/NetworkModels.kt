package com.example.app_cab
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val identifiant: String,
    val mot_de_passe: String,
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user_id: Int?,
    val role: String?
)

data class ProductResponse(
    val success: Boolean,
    val products: List<Product>
)

data class BarcodeResponse(
    val success: Boolean,
    val exists: Boolean,
    val product: Product?,
    val message: String?
)

data class AddProductResponse(
    val success: Boolean,
    val message: String
)

// Modèles pour l'historique et les scans
data class HistoryItem(
    val id: Int?,
    val action_type: String?,
    val description: String?,
    val date_action: String?
)

data class HistoryResponse(
    val success: Boolean,
    val history: List<HistoryItem> // Correction ici : on utilise HistoryItem
)

data class UserDashboardResponse(
    val success: Boolean,
    val total_articles: Int,
    val scans_jour: Int,
    val dernieres_actions: List<UserActionItem>
)

data class UserActionItem(
    val id: Int,
    val type: String,
    val description: String,
    val time: String
)

data class UpdateProfileRequest(
    val user_id: Int,
    val username: String,
    val password: String
)
data class GenericResponse(
    val success: Boolean,
    val message: String?
)

data class ForgotPasswordRequest(
    val identifiant: String,
    val nouveau_mot_de_passe: String
)
