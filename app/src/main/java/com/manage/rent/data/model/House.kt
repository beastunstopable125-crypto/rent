package com.manage.rent.data.model

import com.google.firebase.firestore.PropertyName

data class House(
    var id: String = "",
    var number: String = "",
    var rentAmount: Double = 20000.0,
    @get:PropertyName("isOccupied")
    @set:PropertyName("isOccupied")
    var isOccupied: Boolean = false,
    var currentTenantId: String? = null
)
