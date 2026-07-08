package com.example.app_cab

data class Product(
    val id: Int,
    val code_barre: String,
    val nom: String,
    val dosage: String,
    val forme: String,
    val quantite: Int,
    val date_peremption: String,
    val emplacement: String,
    val date_dernier_scan: String? = null
)