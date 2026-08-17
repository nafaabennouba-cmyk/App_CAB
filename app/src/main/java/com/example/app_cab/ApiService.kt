package com.example.app_cab

import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Query
import retrofit2.http.Field

interface ApiService {

    @FormUrlEncoded
    @POST("add_product.php")
    suspend fun addProduct(
        @Field("code_barre") barcode: String,
        @Field("nom_medicament") name: String,
        @Field("quantite") quantity: Int,
        @Field("dosage") dosage: String,
        @Field("forme") form: String,
        @Field("emplacement") location: String,
        @Field("user_id") userId: Int // <--- Ajouté ici
    ): AddProductResponse

    @POST("login.php")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("get_products.php")
    suspend fun getProducts(): ProductResponse

    @GET("check_barcode.php")
    suspend fun checkBarcode(
        @Query("code_barre") barcode: String,
        @Query("user_id") userId: Int
    ): BarcodeResponse

    @FormUrlEncoded
    @POST("update_stock.php")
    suspend fun updateStock(
        @Field("id") id: Int,
        @Field("quantite") quantite: Int,
        @Field("user_id") userId: Int
    ): ProductResponse

    @GET("get_history.php")
    suspend fun getScanHistory(): HistoryResponse

    // --- Ajout de la fonction de suppression ---
    @FormUrlEncoded
    @POST("delete_product.php")
    suspend fun deleteProduct(
        @Field("id") id: Int
    ): ProductResponse

    @GET("get_user_dashboard.php")
    suspend fun getUserDashboard(
        @Query("user_id") userId: Int
    ): UserDashboardResponse

    @POST("update_profile.php")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): GenericResponse

    @POST("forgot_password.php")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): GenericResponse

    @GET("scan_product.php")
    suspend fun recordScan(
        @Query("code_barre") codeBarre: String,
        @Query("user_id") userId: Int
    ): ProductResponse

    companion object {
        private const val BASE_URL = "http://10.0.2.2/api_stock/"

        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(GsonBuilder().setLenient().create()))
                .build()
                .create(ApiService::class.java)
        }
    }

}