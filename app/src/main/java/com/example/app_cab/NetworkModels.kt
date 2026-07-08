package com.example.app_cab

// Ce que l'application envoie au PHP
data class LoginRequest(
    val identifiant: String,
    val mot_de_passe: String
)

// Ce que le PHP renvoie à l'application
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
    val product: Product?, // Sera null si exists = false
    val message: String?
)

data class AddProductResponse(
    val success: Boolean,
    val message: String
)