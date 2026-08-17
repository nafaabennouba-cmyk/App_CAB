package com.example.app_cab

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val remoteId: Int? = null,
    val codeBarre: String = "",
    val nom: String,
    val quantite: Int,
    val dosage: String = "", // <--- Valeur par défaut (évite de casser l'ancien code)
    val form: String = "",   // <--- Valeur par défaut (évite de casser l'ancien code)
    val emplacement: String,
    val isSynced: Boolean = true
)