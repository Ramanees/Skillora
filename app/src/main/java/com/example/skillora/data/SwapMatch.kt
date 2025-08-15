package com.example.skillora.data // Example package, adjust as needed

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Call

// Data class to match the JSON keys from your PHP script.
data class SwapMatch(
    @SerializedName("instructor_name") val instructor_name: String?,
    @SerializedName("avatar_url") val avatar_url: String?,
    @SerializedName("domain_name") val domain_name: String?,
    @SerializedName("course_name") val course_name: String?,
    @SerializedName("experience") val experience: String?,
    @SerializedName("level") val level: String?,
    @SerializedName("error") val error: String? // Add a field to handle error messages from the PHP
)

// Define your Retrofit API service interface
interface ApiService {
    @GET("get_swap_matches.php") // Replace with your actual endpoint
    fun getSwapMatches(@Query("email") email: String): retrofit2.Call<List<SwapMatch>>
}

// Retrofit Client Singleton
object RetrofitClient {
    private const val BASE_URL = "https://ngkjx5pt-80.inc1.devtunnels.ms/skillora-backend/" // IMPORTANT: Replace with your actual base URL

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
