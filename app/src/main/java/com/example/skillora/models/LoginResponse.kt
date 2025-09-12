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
    val instructor_id: String?,
    val course_name: String?,
    val domain_name: String?,
    val instructor_name: String?,
    val level: String?,
    val avatar_url: String?,
    val description: String? = null,
    val instructor_profession: String? = null
) : Parcelable

data class SwapRequestPayload(
    val senderId: Int,
    val receiverId: Int,
    val courseId: Int
)

// Data class for the JSON you receive
data class SwapRequest(
    val request_id: Int,
    val status: String,
    val sender_name: String,
    val sender_id: String?,
    val sender_role: String?, // ✅ ADD THIS
    val sender_experience: String?,
    val sender_avatar: String,
    val course_name: String,
    val domain: String,
    val course_id: String?,
    val instructor_id: String?,
    val instructor_name: String?,
    val level: String?,
    val avatar_url: String?,
    val description: String?,
    val instructor_profession: String?
)


@Parcelize
data class SentRequest(
    val request_id: Int?,
    val status: String?,
    val receiver_name: String?,
    val avatar_url: String?,
    val course_name: String?,
    val domain: String?,
    val course_id: String?,
    val experience: String?,
    val description: String?,
    val instructor_id: String?,
    val level: String?
) : Parcelable

data class ReceivedRequest(
    @SerializedName("request_id")
    val requestId: Int?,

    @SerializedName("status")
    val status: String?,

    @SerializedName("sender_name")
    val senderName: String?,

    @SerializedName("sender_avatar")
    val senderAvatar: String?,

    @SerializedName("sender_role")
    val senderRole: String?,

    @SerializedName("sender_experience")
    val senderExperience: String?,

    // These fields describe YOUR course, which the sender is requesting
    @SerializedName("course_name")
    val requestedCourseName: String?,

    @SerializedName("domain")
    val requestedCourseDomain: String?,

    @SerializedName("id")
    val requestedCourseId: String?
)

data class SwapResponsePayload(
    @SerializedName("request_id")
    val requestId: Int,
    @SerializedName("new_status")
    val newStatus: String
)
