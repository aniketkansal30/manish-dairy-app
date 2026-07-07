package com.example.data.network

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private var currentUrl: String = "https://manish-dairy-backend-app.onrender.com/"
    private var context: Context? = null
    private var apiService: ApiService? = null
    
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    fun initialize(ctx: Context) {
        context = ctx.applicationContext
        rebuildRetrofit()
    }

    fun updateBaseUrl(newUrl: String) {
        val sanitized = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        if (currentUrl != sanitized) {
            currentUrl = sanitized
            rebuildRetrofit()
        }
    }

    fun updateToken(newToken: String?) {
        // The token is read dynamically from DataStore via PreferencesManager in AuthenticationInterceptor,
        // so we don't need to manually store it here, but we rebuild to refresh any cached state if needed.
        rebuildRetrofit()
    }

    private fun rebuildRetrofit() {
        val ctx = context
        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(LoggingInterceptor())

        if (ctx != null) {
            clientBuilder.addInterceptor(AuthenticationInterceptor(ctx))
        }

        val retrofit = Retrofit.Builder()
            .baseUrl(currentUrl)
            .client(clientBuilder.build())
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        apiService = retrofit.create(ApiService::class.java)
    }

    fun getService(): ApiService {
        val service = apiService
        if (service != null) return service
        rebuildRetrofit()
        return apiService ?: throw IllegalStateException("ApiClient has not been successfully initialized.")
    }
}
