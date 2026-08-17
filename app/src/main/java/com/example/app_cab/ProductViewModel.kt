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

    fun insertNewProduct(product: ProductEntity, userId: Int = 1) {
        viewModelScope.launch {
            var isSuccess = false
            try {
                apiService.addProduct(
                    barcode = product.codeBarre,
                    name = product.nom,
                    quantity = product.quantite,
                    dosage = product.dosage,
                    form = product.form,
                    location = product.emplacement,
                    userId = userId
                )
                isSuccess = true
            } catch (e: Exception) {
                isSuccess = false
                e.printStackTrace()
            }

            val productToSave = product.copy(isSynced = isSuccess)
            productDao.insertProduct(productToSave)
        }
    }

    fun refreshProducts() {
        viewModelScope.launch {
            try {
                // ÉTAPE 1 : SYNCHRONISATION MONTANTE (PUSH)
                val unsyncedProducts = productDao.getUnsyncedProducts()
                for (product in unsyncedProducts) {
                    try {
                        // Cas particulier : Si le produit a un remoteId mais est marqué comme "à supprimer" (quantité -999 ou autre astuce,
                        // ou géré via une file. Ici, si l'API de suppression doit être appelée au retour :)
                        if (product.remoteId != null && product.remoteId != 0 && product.quantite == -999) {
                            apiService.deleteProduct(product.remoteId)
                            // Une fois supprimé sur le serveur, on nettoie définitivement la ligne locale de Room
                            productDao.deleteProduct(product)
                            continue
                        }

                        if (product.remoteId == null || product.remoteId == 0) {
                            apiService.addProduct(
                                barcode = product.codeBarre,
                                name = product.nom,
                                quantity = product.quantite,
                                dosage = product.dosage,
                                form = product.form,
                                location = product.emplacement,
                                userId = 1
                            )
                        } else {
                            apiService.updateStock(
                                id = product.remoteId,
                                quantite = product.quantite,
                                userId = 1
                            )
                        }
                        productDao.updateProduct(product.copy(isSynced = true))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // ÉTAPE 2 : SYNCHRONISATION DESCENDANTE (PULL)
                val response = apiService.getProducts()
                if (response.success && response.products != null) {
                    val remoteEntities = response.products.map { product ->
                        ProductEntity(
                            remoteId = product.id,
                            codeBarre = product.code_barre ?: "",
                            nom = product.nom ?: "Inconnu",
                            quantite = product.quantite,
                            dosage = product.dosage ?: "",
                            form = product.forme ?: "",
                            emplacement = product.emplacement ?: "",
                            isSynced = true
                        )
                    }

                    // On supprime uniquement les éléments synchronisés propres
                    productDao.deleteSyncedProducts()

                    // On récupère ce qui reste non synchronisé (modifications en attente OU suppressions en attente)
                    val remainingUnsynced = productDao.getUnsyncedProducts()
                    val unsyncedBarcodes = remainingUnsynced.map { x -> x.codeBarre }

                    // On n'insère pas les produits qui ont une action locale en attente (ex: suppression en attente avec quantite = -999)
                    val entitiesToInsert = remoteEntities.filter { remoteEntity ->
                        remoteEntity.codeBarre !in unsyncedBarcodes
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
        val cleanedBarcode = barcode.trim()
        viewModelScope.launch {
            try {
                val product = productDao.searchProductByBarcode(cleanedBarcode)
                onResult(product)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(null)
            }
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            val existingProduct = productDao.searchProductByBarcode(product.codeBarre)
            val targetProduct = existingProduct ?: product

            if (targetProduct.remoteId != null && targetProduct.remoteId != 0) {
                try {
                    // Essai en ligne direct
                    apiService.deleteProduct(targetProduct.remoteId)
                    // Suppression locale physique
                    productDao.deleteProduct(targetProduct)
                } catch (e: Exception) {
                    // HORS-LIGNE : L'appel échoue.
                    // Astuce robuste : Au lieu de le supprimer complètement de Room (ce qui fait qu'on oublie son remoteId),
                    // on le garde en base mais avec une quantité sentinelle (-999) et isSynced = false.
                    // Ainsi, l'UI le masque (ou tu peux filtrer les quantite == -999 dans ton affichage si besoin,
                    // ou utiliser la suppression simple si tu acceptes qu'il revienne une fois en ligne).

                    // Option la plus simple sans modifier l'UI : On supprime localement pour vider l'écran,
                    // et on insère une ligne "fantôme" non synchronisée avec quantite = -999 pour que l'Étape 1 prépare le delete au retour du réseau :
                    productDao.deleteProduct(targetProduct) // Disparaît de l'écran instantanément

                    val pendingDelete = targetProduct.copy(
                        quantite = -999, // Indicateur de suppression en attente
                        isSynced = false
                    )
                    productDao.insertProduct(pendingDelete)

                    e.printStackTrace()
                }
            } else {
                // Produit jamais synchronisé avec le serveur, on le supprime simplement en local
                productDao.deleteProduct(targetProduct)
            }
        }
    }
}