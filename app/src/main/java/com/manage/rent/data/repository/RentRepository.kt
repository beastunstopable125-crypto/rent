package com.manage.rent.data.repository

import com.manage.rent.data.model.*
import kotlinx.coroutines.flow.Flow

interface RentRepository {
    fun getHouses(): Flow<List<House>>
    fun getTenants(): Flow<List<Tenant>>
    fun getTenantById(id: String): Flow<Tenant?>
    fun getPayments(): Flow<List<Payment>>
    fun getPaymentsByMonth(month: Int, year: Int): Flow<List<Payment>>
    suspend fun addTenant(tenant: Tenant, houseId: String)
    suspend fun removeTenant(tenantId: String, houseId: String)
    suspend fun updateTenant(tenant: Tenant)
    suspend fun addPayment(payment: Payment)
    fun getCaretaker(): Flow<Caretaker>
    suspend fun updateCaretaker(caretaker: Caretaker)
    
    // User Profile
    fun getUserProfile(uid: String): Flow<UserProfile?>
    suspend fun updateUserProfile(profile: UserProfile)
    
    // New methods for totals
    fun getDashboardStats(): Flow<DashboardStats>
}

data class DashboardStats(
    val totalRevenue: Double = 0.0,
    val pendingBalance: Double = 0.0,
    val occupancyRate: Float = 0f,
    val recentPayments: List<Payment> = emptyList(),
    val totalHouses: Int = 0,
    val occupiedHouses: Int = 0
)
