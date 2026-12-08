package com.example.ucp2.service

import com.example.ucp2.data.model.ApiResponse
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse
import com.example.ucp2.data.model.RegisterRequest
import com.example.ucp2.data.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TernakApiService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @GET("hewan")
    suspend fun getHewanList(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): ApiResponse<List<Hewan>>

    @GET("hewan/{id}")
    suspend fun getHewan(@Path("id") id: Int): ApiResponse<Hewan>

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): ApiResponse<Hewan>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): ApiResponse<Hewan>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): ApiResponse<Any>
}