package com.example.data.network

import android.content.Context
import com.example.data.pref.PreferencesManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthenticationInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val prefs = PreferencesManager(context)
        val token = prefs.authToken
        val original = chain.request()
        val requestBuilder = original.newBuilder()
        if (!token.isNullOrEmpty()) {
            requestBuilder.header("Authorization", "Bearer $token")
            requestBuilder.header("x-auth-token", token)
        }
        return chain.proceed(requestBuilder.build())
    }
}
