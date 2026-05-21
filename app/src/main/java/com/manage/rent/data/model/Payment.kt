package com.manage.rent.data.model

data class Payment(
    val id: String = "",
    val tenantId: String = "",
    val tenantName: String = "",
    val houseNumber: String = "",
    val amount: Double = 0.0,
    val date: Long = System.currentTimeMillis(),
    val month: Int = 0, // 0-11
    val year: Int = 0,
    val status: String = "SUCCESS", // SUCCESS, PENDING, FAILED
    val transactionId: String = ""
)
