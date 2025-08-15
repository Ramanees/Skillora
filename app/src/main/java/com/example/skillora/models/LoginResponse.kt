package com.example.skillora

import com.google.gson.annotations.SerializedName
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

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

@Parcelize // Annotation goes here
data class Course(
    val course_id: String?,
    val course_name: String?,
    val domain_name: String?,
    val instructor_name: String?,
    val level: String?,
    val avatar_url: String?,
    val description: String? = null,
    val instructor_profession: String? = null
) : Parcelable

