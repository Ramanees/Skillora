package com.example.skillora

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    val status: String,
    val message: String,
    val data: UserData? // <-- no error now
)

data class UserData(
    val user_id: Int,
    val user_name: String,
    val user_email: String
)

data class Category(
    val id: String,
    val name: String,
    @SerializedName("image")
    val imageUrl: String
)