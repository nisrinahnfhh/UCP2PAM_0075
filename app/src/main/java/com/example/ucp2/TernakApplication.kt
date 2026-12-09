package com.example.ucp2

import android.app.Application
import android.content.Context
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.service.ApiConfig
import com.example.ucp2.service.AuthInterceptor
import com.example.ucp2.service.TernakApiService
import com.example.ucp2.data.repository.TernakRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Wadah dependensi (manual DI) supaya ViewModel gampang dibuat lewat Factory. */
class AppContainer(context: Context) {

    val tokenManager = TokenManager(context)

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
            redactHeader("Authorization")
        })
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService: TernakApiService = retrofit.create(TernakApiService::class.java)

    val repository = TernakRepository(apiService, tokenManager)
}

class TernakApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}