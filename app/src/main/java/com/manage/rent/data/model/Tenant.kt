package com.manage.rent.data.model

data class Tenant(
    var id: String = "",
    var fullName: String = "",
    var phoneNumber: String = "",
    var houseNumber: String = "",
    var moveInDate: Long = System.currentTimeMillis(),
    var totalPaid: Double = 0.0,
    var rentBalance: Double = 20000.0,
    var monthlyRent: Double = 20000.0,
    var active: Boolean = true,
    var lastPaymentDate: Long? = null,
    var status: String = "DUE" // PAID, DUE, OVERDUE, PARTIAL
)
