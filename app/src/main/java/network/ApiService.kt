package com.example.eventkampus.network

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class AuthRequest(val idToken: String)
data class AuthResponse(val success: Boolean, val userId: String, val name: String, val email: String)
data class RegisterEventRequest(val userId: String, val eventId: Int, val register: Boolean)
data class SimpleResponse(val success: Boolean, val message: String)

interface ApiService {
    @POST("api/auth/google")
    fun loginWithGoogle(@Body request: AuthRequest): Call<AuthResponse>

    @POST("api/events/register")
    fun registerEvent(@Body request: RegisterEventRequest): Call<SimpleResponse>

    @GET("api/events/my-events")
    fun getRegisteredEvents(@Query("userId") userId: String): Call<List<Int>>
}

object ApiClient {
    // 10.0.2.2 adalah IP loopback emulator Android untuk mengakses localhost komputer host (tempat Docker berjalan)
    private const val BASE_URL = "http://10.0.2.2:5001/"

    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
