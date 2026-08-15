package com.example.app_cab

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow // N'oublie pas d'importer Flow

@Dao
interface ProductDao {

    // Récupérer tous les produits sous forme de flux réactif (PAS de suspend ici)
    @Query("SELECT * FROM local_products")
    fun getAllProducts(): Flow<List<ProductEntity>>

    // Insérer ou remplacer un produit (utile lors de la synchronisation depuis le serveur)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    // Insérer une liste complète de produits d'un coup
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    // Récupérer uniquement les éléments qui n'ont pas encore été synchronisés avec le serveur MySQL
    @Query("SELECT * FROM local_products WHERE isSynced = 0")
    suspend fun getUnsyncedProducts(): List<ProductEntity>

    // Mettre à jour l'état de synchronisation après un envoi réussi au serveur
    @Query("UPDATE local_products SET isSynced = 1 WHERE localId = :localId")
    suspend fun markAsSynced(localId: Int)

    // Vider la table si besoin
    @Query("DELETE FROM local_products")
    suspend fun deleteAll()

    @Query("DELETE FROM local_products WHERE isSynced = 1")
    suspend fun deleteSyncedProducts()

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("SELECT * FROM local_products WHERE remoteId = :productId OR nom LIKE '%' || :query || '%'")
    suspend fun searchProduct(productId: Int, query: String): ProductEntity?
}