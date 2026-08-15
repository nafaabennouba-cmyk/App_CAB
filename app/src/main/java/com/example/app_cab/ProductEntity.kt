package com.example.app_cab

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val remoteId: Int? = null, // ID distant MySQL
    val nom: String,
    val quantite: Int,
    val emplacement: String,
    val isSynced: Boolean = true // false si modifié/ajouté hors-ligne

)