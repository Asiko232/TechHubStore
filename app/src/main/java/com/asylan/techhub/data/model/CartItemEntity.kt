package com.asylan.techhub.data.model

data class CartItemEntity(
    val productId: Int,
    val title: String,
    val price: Double,
    val imageUrl: String,
    var quantity: Int = 1
)
