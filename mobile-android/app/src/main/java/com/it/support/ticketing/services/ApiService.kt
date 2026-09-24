package com.it.support.ticketing.services

import com.it.support.ticketing.BuildConfig
import com.it.support.ticketing.models.*
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface TicketingApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @GET("auth/me")
    suspend fun getMe(@Header("Authorization") token: String): Response<ApiResponse<User>>

    @GET("tickets")
    suspend fun getTickets(@Header("Authorization") token: String): Response<ApiResponse<List<TicketResponse>>>

    @GET("tickets/{id}")
    suspend fun getTicket(@Header("Authorization") token: String, @Path("id") id: Int): Response<ApiResponse<TicketResponse>>

    @POST("tickets")
    suspend fun createTicket(@Header("Authorization") token: String, @Body ticket: TicketCreateRequest): Response<ApiResponse<TicketResponse>>

    @PATCH("tickets/{id}")
    suspend fun updateStatus(@Header("Authorization") token: String, @Path("id") id: Int, @Body body: StatusUpdate): Response<ApiResponse<TicketResponse>>

    @POST("tickets/{id}/comments")
    suspend fun addComment(@Header("Authorization") token: String, @Path("id") id: Int, @Body comment: CommentRequest): Response<ApiResponse<CommentResponse>>

    @Multipart
    @POST("tickets/{id}/attachments")
    suspend fun uploadAttachment(@Header("Authorization") token: String, @Path("id") id: Int, @Part file: MultipartBody.Part): Response<ApiResponse<AttachmentResponse>>
}

data class TicketCreateRequest(val title: String, val description: String, val department: String, val priority: String)
data class StatusUpdate(val status: String)
data class CommentRequest(val body: String)

object RetrofitClient {
    private var _baseUrl: String = "http://10.0.2.2:3000/api/"
    val BASE_URL: String get() = _baseUrl

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var _retrofit: Retrofit = buildRetrofit(_baseUrl)
    private var _api: TicketingApi = _retrofit.create(TicketingApi::class.java)

    val api: TicketingApi get() = _api

    fun updateBaseUrl(newUrl: String) {
        val formatted = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        _baseUrl = formatted
        _retrofit = buildRetrofit(formatted)
        _api = _retrofit.create(TicketingApi::class.java)
    }

    private fun buildRetrofit(url: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(url)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
