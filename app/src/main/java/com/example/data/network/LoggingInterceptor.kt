package com.example.data.network

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response

class LoggingInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        Log.d("API_REQUEST", "--> ${request.method} ${request.url}")
        request.headers.forEach { pair ->
            Log.d("API_REQUEST", "${pair.first}: ${pair.second}")
        }
        val response = chain.proceed(request)
        Log.d("API_RESPONSE", "<-- ${response.code} ${request.url}")
        return response
    }
}
