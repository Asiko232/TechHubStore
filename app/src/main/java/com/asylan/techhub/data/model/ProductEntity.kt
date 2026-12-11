package com.asylan.techhub.data.model

data class ProductEntity(
    val id: Int = 0,
    val title: String,
    val category: String,
    val price: Double,
    val originalPrice: Double = 0.0,
    val rating: Float = 4.8f,
    val reviewsCount: Int = 24,
    val imageUrl: String,
    val description: String,
    val specs: String,
    val isFeatured: Boolean = false,
    var isFavorite: Boolean = false
)
