package com.example.app_cab

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val productDao = database.productDao()
    private val apiService = ApiService.create()

    val products: StateFlow<List<ProductEntity>> = productDao.getAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        refreshProducts()
    }

    fun refreshProducts() {
        viewModelScope.launch {
            try {
                // ÉTAPE 1 : SYNCHRONISATION MONTANTE (PUSH)
                val unsyncedProducts = productDao.getUnsyncedProducts()
                for (product in unsyncedProducts) {
                    try {
                        apiService.updateStock(
                            id = product.remoteId ?: 0,
                            quantite = product.quantite,
                            userId = 1
                        )
                        productDao.updateProduct(product.copy(isSynced = true))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // ÉTAPE 2 : SYNCHRONISATION DESCENDANTE (PULL)
                val response = apiService.getProducts()
                if (response.success && response.products != null) {
                    productDao.deleteSyncedProducts()

                    val remoteEntities = response.products.map { product ->
                        ProductEntity(
                            remoteId = product.id,
                            codeBarre = product.code_barre ?: "",
                            nom = product.nom ?: "Inconnu",
                            quantite = product.quantite,
                            emplacement = product.emplacement ?: "",
                            isSynced = true
                        )
                    }

                    val remainingUnsynced = productDao.getUnsyncedProducts()
                    val unsyncedRemoteIds = remainingUnsynced.mapNotNull { it.remoteId }

                    val entitiesToInsert = remoteEntities.filter { remoteEntity ->
                        remoteEntity.remoteId !in unsyncedRemoteIds
                    }

                    if (entitiesToInsert.isNotEmpty()) {
                        productDao.insertAll(entitiesToInsert)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateProductQuantity(product: ProductEntity, newQuantity: Int, currentUserId: Int) {
        viewModelScope.launch {
            var isSuccess = false
            try {
                apiService.updateStock(
                    id = product.remoteId ?: 0,
                    quantite = newQuantity,
                    userId = currentUserId
                )
                isSuccess = true
            } catch (e: Exception) {
                isSuccess = false
                e.printStackTrace()
            }

            val existingProduct = productDao.searchProductByBarcode(product.codeBarre)

            if (existingProduct != null) {
                val updatedProduct = existingProduct.copy(
                    quantite = newQuantity,
                    isSynced = isSuccess
                )
                productDao.updateProduct(updatedProduct)
            } else {
                val fallbackProduct = product.copy(
                    quantite = newQuantity,
                    isSynced = isSuccess
                )
                productDao.updateProduct(fallbackProduct)
            }
        }
    }

    fun searchProductForScan(barcode: String, onResult: (ProductEntity?) -> Unit) {
        // On nettoie le code-barres scanné (suppression des espaces et sauts de ligne)
        val cleanedBarcode = barcode.trim()

        viewModelScope.launch {
            try {
                val product = productDao.searchProductByBarcode(cleanedBarcode)
                android.util.Log.d("ScanDebug", "Recherche du code 'supprimé espaces' -> [$cleanedBarcode] -> Résultat trouvé : ${product?.nom ?: "Aucun"}")
                onResult(product)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(null)
            }
        }
    }

    // --- FONCTION DE SUPPRESSION (MySQL + Room) ---
    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            try {
                // 1. Supprime de la base de données distante MySQL via l'API
                if (product.remoteId != null && product.remoteId != 0) {
                    apiService.deleteProduct(product.remoteId)
                }

                // 2. Supprime de la base de données locale Room
                productDao.deleteProduct(product)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}