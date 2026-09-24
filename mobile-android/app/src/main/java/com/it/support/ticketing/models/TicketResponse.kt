package com.it.support.ticketing.models

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)

data class TicketResponse(
    val id: Int = 0,
    val code: String = "",
    val title: String = "",
    val description: String = "",
    val department: String = "",
    val priority: String = "MEDIUM",
    val status: String = "OPEN",
    
    @SerializedName("reporter", alternate = ["user_ticket_reporterIdTouser"])
    val reporter: UserInfo? = null,
    
    @SerializedName("assignee", alternate = ["user_ticket_assigneeIdTouser"])
    val assignee: UserInfo? = null,
    
    val slaDue: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    
    @SerializedName("attachments", alternate = ["attachment"])
    val attachments: List<AttachmentResponse> = emptyList(),
    
    @SerializedName("comments", alternate = ["comment"])
    val comments: List<CommentResponse> = emptyList()
)

data class UserInfo(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val division: String? = null,
    val role: String = "USER"
)

data class AttachmentResponse(
    val id: Int = 0,
    val filename: String = "",
    val path: String = "",
    val mimeType: String? = null,
    val createdAt: String? = null
)

data class CommentResponse(
    val id: Int = 0,
    val body: String = "",
    val createdAt: String? = null,
    @SerializedName("author", alternate = ["user"])
    val author: UserInfo? = null
)
