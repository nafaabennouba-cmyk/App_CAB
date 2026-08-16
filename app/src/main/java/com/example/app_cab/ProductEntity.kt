package com.example.app_cab

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val remoteId: Int? = null, // ID distant MySQL (ex: 26, 27, 28)
    val codeBarre: String = "", // <--- Valeur par défaut pour éviter de bloquer le code existant
    val nom: String,
    val quantite: Int,
    val emplacement: String,
    val isSynced: Boolean = true
)