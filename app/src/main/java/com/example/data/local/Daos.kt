package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BranchDao {
    @Query("SELECT * FROM branches")
    fun getAllBranches(): Flow<List<Branch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranch(branch: Branch)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranches(branches: List<Branch>)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE branchId = :branchId AND isDeleted = 0")
    fun getCustomersByBranch(branchId: String): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerById(id: String): Customer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(customers: List<Customer>)

    @Query("DELETE FROM customers WHERE branchId = :branchId")
    suspend fun clearCustomersByBranch(branchId: String)

    @Query("UPDATE customers SET isDeleted = 1, isSynced = 0, lastUpdated = :timestamp WHERE id = :id")
    suspend fun deleteCustomerSoft(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM customers WHERE isSynced = 0")
    suspend fun getUnsyncedCustomers(): List<Customer>
}

@Dao
interface MilkCollectionDao {
    @Query("SELECT * FROM milk_collections WHERE branchId = :branchId AND isDeleted = 0 ORDER BY date DESC, id DESC")
    fun getCollectionsByBranch(branchId: String): Flow<List<MilkCollection>>

    @Query("SELECT * FROM milk_collections WHERE customerId = :customerId AND isDeleted = 0 ORDER BY date DESC")
    fun getCollectionsByCustomer(customerId: String): Flow<List<MilkCollection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: MilkCollection)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollections(collections: List<MilkCollection>)

    @Query("DELETE FROM milk_collections WHERE branchId = :branchId")
    suspend fun clearCollectionsByBranch(branchId: String)

    @Query("UPDATE milk_collections SET isDeleted = 1, isSynced = 0, lastUpdated = :timestamp WHERE id = :id")
    suspend fun deleteCollectionSoft(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM milk_collections WHERE isSynced = 0")
    suspend fun getUnsyncedCollections(): List<MilkCollection>
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills WHERE branchId = :branchId AND isDeleted = 0 ORDER BY startDate DESC")
    fun getBillsByBranch(branchId: String): Flow<List<Bill>>

    @Query("SELECT * FROM bills WHERE customerId = :customerId AND isDeleted = 0 ORDER BY startDate DESC")
    fun getBillsByCustomer(customerId: String): Flow<List<Bill>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: Bill)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBills(bills: List<Bill>)

    @Query("DELETE FROM bills WHERE branchId = :branchId")
    suspend fun clearBillsByBranch(branchId: String)

    @Query("UPDATE bills SET isDeleted = 1, isSynced = 0, lastUpdated = :timestamp WHERE id = :id")
    suspend fun deleteBillSoft(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM bills WHERE isSynced = 0")
    suspend fun getUnsyncedBills(): List<Bill>
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE branchId = :branchId AND isDeleted = 0 ORDER BY date DESC, id DESC")
    fun getPaymentsByBranch(branchId: String): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE customerId = :customerId AND isDeleted = 0 ORDER BY date DESC")
    fun getPaymentsByCustomer(customerId: String): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<Payment>)

    @Query("DELETE FROM payments WHERE branchId = :branchId")
    suspend fun clearPaymentsByBranch(branchId: String)

    @Query("UPDATE payments SET isDeleted = 1, isSynced = 0, lastUpdated = :timestamp WHERE id = :id")
    suspend fun deletePaymentSoft(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM payments WHERE isSynced = 0")
    suspend fun getUnsyncedPayments(): List<Payment>
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE branchId = :branchId AND isDeleted = 0")
    fun getProductsByBranch(branchId: String): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Query("DELETE FROM products WHERE branchId = :branchId")
    suspend fun clearProductsByBranch(branchId: String)
}

