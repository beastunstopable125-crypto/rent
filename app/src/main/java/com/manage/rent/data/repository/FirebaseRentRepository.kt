package com.manage.rent.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.manage.rent.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseRentRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : RentRepository {

    private val housesCollection = firestore.collection("houses")
    private val tenantsCollection = firestore.collection("tenants")
    private val paymentsCollection = firestore.collection("payments")
    private val settingsCollection = firestore.collection("settings")
    private val usersCollection = firestore.collection("users")

    override fun getHouses(): Flow<List<House>> = callbackFlow {
        val subscription = housesCollection.addSnapshotListener { snapshot, error ->
            if (snapshot != null) {
                val dbHouses = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(House::class.java)?.apply {
                        id = doc.id
                        if (number.isBlank()) number = doc.id
                        // Ensure we get the correct boolean value from Firestore
                        isOccupied = doc.getBoolean("isOccupied") ?: false
                    }
                }
                
                val expectedNumbers = (1..10).map { "A$it" }
                val missingNumbers = expectedNumbers.filter { num -> 
                    dbHouses.none { it.number == num }
                }
                
                if (missingNumbers.isNotEmpty()) {
                    missingNumbers.forEach { num ->
                        val houseData = mapOf(
                            "id" to num,
                            "number" to num,
                            "isOccupied" to false,
                            "rentAmount" to 20000.0
                        )
                        housesCollection.document(num).set(houseData)
                    }
                }

                val allHouses = expectedNumbers.map { num ->
                    dbHouses.find { it.number == num } ?: House(id = num, number = num, isOccupied = false)
                }
                
                // Sort naturally: A1, A2, ..., A10
                val sortedHouses = allHouses.sortedWith(compareBy({ it.number.take(1) }, { it.number.drop(1).toIntOrNull() ?: 0 }))
                trySend(sortedHouses)
            }
        }
        awaitClose { subscription.remove() }
    }

    override fun getTenants(): Flow<List<Tenant>> = callbackFlow {
        val subscription = tenantsCollection.whereEqualTo("active", true)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Tenant::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    override fun getTenantById(id: String): Flow<Tenant?> = callbackFlow {
        val subscription = tenantsCollection.document(id)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    trySend(snapshot.toObject(Tenant::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    override fun getPayments(): Flow<List<Payment>> = callbackFlow {
        val subscription = paymentsCollection.orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Payment::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    override fun getPaymentsByMonth(month: Int, year: Int): Flow<List<Payment>> = callbackFlow {
        val subscription = paymentsCollection
            .whereEqualTo("month", month)
            .whereEqualTo("year", year)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Payment::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun addTenant(tenant: Tenant, houseId: String) {
        val tenantId = tenantsCollection.document().id
        val newTenant = tenant.copy(id = tenantId, active = true)
        
        firestore.runBatch { batch ->
            batch.set(tenantsCollection.document(tenantId), newTenant)
            
            // Update house using a map to ensure field names match exactly
            val houseData = mapOf(
                "id" to houseId,
                "number" to houseId,
                "isOccupied" to true,
                "currentTenantId" to tenantId,
                "rentAmount" to tenant.monthlyRent
            )
            batch.set(housesCollection.document(houseId), houseData)
        }.await()
    }

    override suspend fun removeTenant(tenantId: String, houseId: String) {
        firestore.runBatch { batch ->
            batch.update(tenantsCollection.document(tenantId), "active", false)
            batch.update(housesCollection.document(houseId), mapOf(
                "isOccupied" to false,
                "currentTenantId" to null
            ))
        }.await()
    }

    override suspend fun updateTenant(tenant: Tenant) {
        tenantsCollection.document(tenant.id).set(tenant).await()
    }

    override suspend fun addPayment(payment: Payment) {
        val paymentId = paymentsCollection.document().id
        val calendar = java.util.Calendar.getInstance()
        val year = calendar.get(java.util.Calendar.YEAR)
        val month = calendar.get(java.util.Calendar.MONTH) + 1
        val transactionId = "RF-$year-${String.format("%02d", month)}-${UUID.randomUUID().toString().take(5).uppercase()}"
        
        val newPayment = payment.copy(id = paymentId, transactionId = transactionId)
        
        firestore.runTransaction { transaction ->
            val tenantRef = tenantsCollection.document(payment.tenantId)
            val tenantSnapshot = transaction.get(tenantRef)
            
            val currentPaid = tenantSnapshot.getDouble("totalPaid") ?: 0.0
            val currentBalance = tenantSnapshot.getDouble("rentBalance") ?: 20000.0
            val monthlyRent = tenantSnapshot.getDouble("monthlyRent") ?: 20000.0
            
            val newTotalPaid = currentPaid + payment.amount
            val newBalance = currentBalance - payment.amount
            
            val newStatus = when {
                newBalance <= 0 -> "PAID"
                newBalance < monthlyRent -> "PARTIAL"
                else -> "DUE"
            }
            
            transaction.set(paymentsCollection.document(paymentId), newPayment)
            transaction.update(tenantRef, mapOf(
                "totalPaid" to newTotalPaid,
                "rentBalance" to newBalance,
                "status" to newStatus,
                "lastPaymentDate" to payment.date
            ))
        }.await()
    }

    override fun getCaretaker(): Flow<Caretaker> = callbackFlow {
        val subscription = settingsCollection.document("caretaker")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    trySend(snapshot.toObject(Caretaker::class.java) ?: Caretaker("Brian Mwangi", "+254 712 345 678"))
                } else {
                    trySend(Caretaker("Brian Mwangi", "+254 712 345 678"))
                }
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun updateCaretaker(caretaker: Caretaker) {
        settingsCollection.document("caretaker").set(caretaker).await()
    }

    override fun getUserProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val subscription = usersCollection.document(uid).addSnapshotListener { snapshot, _ ->
            trySend(snapshot?.toObject(UserProfile::class.java))
        }
        awaitClose { subscription.remove() }
    }

    override suspend fun updateUserProfile(profile: UserProfile) {
        usersCollection.document(profile.id).set(profile).await()
    }

    override fun getDashboardStats(): Flow<DashboardStats> = combine(
        getHouses(),
        getPayments(),
        getTenants()
    ) { houses, payments, tenants ->
        val totalHouses = houses.size
        val occupiedHouses = houses.count { it.isOccupied }
        val occupancyRate = if (totalHouses > 0) (occupiedHouses.toFloat() / totalHouses) * 100 else 0f
        
        DashboardStats(
            totalRevenue = payments.sumOf { it.amount },
            pendingBalance = tenants.sumOf { it.rentBalance },
            occupancyRate = occupancyRate,
            recentPayments = payments.take(10),
            totalHouses = totalHouses,
            occupiedHouses = occupiedHouses
        )
    }
}
