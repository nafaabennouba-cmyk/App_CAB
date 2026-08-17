package com.example.app_cab

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    // MODIFIÉ ICI : On masque automatiquement les produits en attente de suppression (-999) pour l'interface
    @Query("SELECT * FROM local_products WHERE quantite != -999")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    // Récupère les produits non synchronisés (modifications, créations ou suppressions en attente)
    @Query("SELECT * FROM local_products WHERE isSynced = 0")
    suspend fun getUnsyncedProducts(): List<ProductEntity>

    @Query("UPDATE local_products SET isSynced = 1 WHERE localId = :localId")
    suspend fun markAsSynced(localId: Int)

    @Query("DELETE FROM local_products")
    suspend fun deleteAll()

    @Query("DELETE FROM local_products WHERE isSynced = 1")
    suspend fun deleteSyncedProducts()

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("SELECT * FROM local_products WHERE codeBarre = :barcode OR nom LIKE '%' || :query || '%'")
    suspend fun searchProduct(barcode: String, query: String): ProductEntity?

    @Query("SELECT * FROM local_products WHERE codeBarre = :barcode LIMIT 1")
    suspend fun searchProductByBarcode(barcode: String): ProductEntity?
}