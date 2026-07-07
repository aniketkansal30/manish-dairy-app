package com.example.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("api/customers")
    suspend fun getCustomers(): List<CustomerDto>

    @GET("api/products")
    suspend fun getProducts(): List<ProductDto>

    @GET("api/bills")
    suspend fun getBills(): BillsResponse
}

data class LoginRequest(val username: String, val password: String)
data class LoginResponse(val token: String, val shopName: String)

data class CustomerDto(
    val _id: String,
    val phone: String,
    val name: String,
    val bills: List<String>? = null
)

data class ProductDto(
    val _id: String,
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val cost: Double,
    val unit: String
)

data class BillsResponse(
    val bills: List<BillDto>
)

data class BillDto(
    val _id: String,
    val id: String,
    val date: String,
    val items: List<BillItemDto>,
    val subtotal: Double,
    val discountPct: Double,
    val discountAmt: Double,
    val total: Double,
    val cost: Double,
    val profit: Double,
    val discountApplied: Boolean,
    val paymentMode: String,
    val customer: BillCustomerDto
)

data class BillItemDto(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val cost: Double,
    val unit: String,
    val qty: Double,
    val total: Double
)

data class BillCustomerDto(
    val name: String,
    val phone: String
)


