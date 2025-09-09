// network/ApiService.kt
package com.example.skillora

import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    // Point this to your PHP file (e.g., https://your-domain.com/login.php)
    @FormUrlEncoded
    @POST("login.php")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Response<LoginResponse>

    @FormUrlEncoded
    @POST("signin.php")  // adjust filename if needed
    suspend fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("phone") phone: String
    ): Response<LoginResponse>  // same structure as login response

    @GET("get_courses_by_category.php")
    fun getCoursesByCategory(@Query("category") category: String): Call<List<Course>>



    @GET("get_swap_matches.php")
    fun getSwapMatches(@Query("email") email: String): Call<List<SwapMatch>>

    @POST("create_request.php")
    fun sendSwapRequest(@Body request: SwapRequestPayload): Call<Void>

    // Function to get received swap requests
    @GET("get_received_requests.php")
    fun getReceivedRequests(@Query("user_id") userId: Int): Call<List<SwapRequest>>

    @GET("get_sent_requests.php")
    fun getSentRequests(@Query("user_id") userId: Int): Call<List<SentRequest>>

}



