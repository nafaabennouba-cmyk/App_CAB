package com.example.app_cab

data class LoginRequest(
    val identifiant: String,
    val mot_de_passe: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user_id: Int?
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
    val product_nom: String?,
    val action_type: String?,
    val date: String?
)

data class HistoryResponse(
    val success: Boolean,
    val history: List<Product> // Utilise directement Product au lieu de HistoryItem
)