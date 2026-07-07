package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "branches")
data class Branch(
    @PrimaryKey val id: String,
    val name: String,
    val location: String
) : Serializable

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val notes: String = "",
    val outstandingBalance: Double = 0.0,
    val branchId: String,
    val photoPath: String? = null,
    val isSynced: Boolean = true,
    val isDeleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "milk_collections")
data class MilkCollection(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val date: String,             // YYYY-MM-DD
    val shift: String,            // "Morning" or "Evening"
    val quantity: Double,         // in Liters
    val fat: Double,              // Fat percentage
    val snf: Double,              // SNF percentage
    val rate: Double,             // Calculated rate per liter
    val amount: Double,           // Calculated total amount (quantity * rate)
    val branchId: String,
    val isSynced: Boolean = true,
    val isDeleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val startDate: String,        // YYYY-MM-DD
    val endDate: String,          // YYYY-MM-DD
    val totalQuantity: Double,
    val avgFat: Double,
    val avgSnf: Double,
    val totalAmount: Double,
    val status: String,           // "Paid" or "Pending"
    val branchId: String,
    val isSynced: Boolean = true,
    val isDeleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val date: String,             // YYYY-MM-DD
    val amount: Double,
    val method: String,           // "Cash", "UPI", "Bank Transfer"
    val branchId: String,
    val isSynced: Boolean = true,
    val isDeleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val cost: Double,
    val unit: String,
    val stock: Int = 100,
    val branchId: String,
    val isSynced: Boolean = true,
    val isDeleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
) : Serializable

