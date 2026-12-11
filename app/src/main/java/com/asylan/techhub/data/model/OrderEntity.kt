package com.asylan.techhub.data.model

data class OrderEntity(
    val orderId: Int = 0,
    val itemsSummary: String,
    val totalPrice: Double,
    val orderDate: String,
    val status: String = "В обработке"
)
