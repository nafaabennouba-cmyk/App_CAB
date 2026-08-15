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
        // Au lancement ou au retour du réseau, on lance la synchro complète
        refreshProducts()
    }

    fun refreshProducts() {
        viewModelScope.launch {
            try {
                // ÉTAPE 1 : SYNCHRONISATION MONTANTE (PUSH)
                // On récupère tout ce qui a été modifié hors-ligne (isSynced = false)
                val unsyncedProducts = productDao.getUnsyncedProducts()
                for (product in unsyncedProducts) {
                    try {
                        // On pousse chaque modification vers MySQL
                        apiService.updateStock(
                            id = product.remoteId ?: 0,
                            quantite = product.quantite,
                            userId = 1 // Remplace par ton ID utilisateur courant si besoin
                        )
                        // Si l'appel réussit, on marque le produit comme synchronisé en local
                        productDao.updateProduct(product.copy(isSynced = true))
                    } catch (e: Exception) {
                        // Si le réseau est encore instable, on laisse isSynced = false pour réessayer plus tard
                        e.printStackTrace()
                    }
                }

                // ÉTAPE 2 : SYNCHRONISATION DESCENDANTE (PULL)
                // Maintenant que les modifs locales ont été envoyées, on récupère le stock frais de MySQL
                val response = apiService.getProducts()
                if (response.success) {
                    productDao.deleteSyncedProducts()

                    val remoteEntities = response.products.map { product ->
                        ProductEntity(
                            remoteId = product.id,
                            nom = product.nom,
                            quantite = product.quantite,
                            emplacement = product.emplacement,
                            isSynced = true
                        )
                    }

                    // On récupère à nouveau la liste des non-synchro (au cas où il y en a eu de nouvelles entre temps)
                    val remainingUnsynced = productDao.getUnsyncedProducts()
                    val unsyncedRemoteIds = remainingUnsynced.mapNotNull { it.remoteId }

                    val entitiesToInsert = remoteEntities.filter { remoteEntity ->
                        remoteEntity.remoteId !in unsyncedRemoteIds
                    }

                    productDao.insertAll(entitiesToInsert)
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
                val response = apiService.updateStock(
                    id = product.remoteId ?: 0,
                    quantite = newQuantity,
                    userId = currentUserId
                )
                isSuccess = true
            } catch (e: Exception) {
                isSuccess = false
                e.printStackTrace()
            }

            // Mise à jour locale dans Room
            val targetId = product.remoteId ?: 0
            val existingProduct = productDao.searchProduct(targetId, "")

            if (existingProduct != null) {
                val updatedProduct = existingProduct.copy(
                    quantite = newQuantity,
                    isSynced = isSuccess // false si hors-ligne, true si l'API a répondu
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

    fun searchProductForScan(productId: Int, onResult: (ProductEntity?) -> Unit) {
        viewModelScope.launch {
            val product = productDao.searchProduct(productId, "")
            onResult(product)
        }
    }
}