package com.asylan.techhub.data.repository

import android.content.Context
import com.asylan.techhub.data.database.TechHubDatabaseHelper
import com.asylan.techhub.data.model.CartItemEntity
import com.asylan.techhub.data.model.FavoriteEntity
import com.asylan.techhub.data.model.OrderEntity
import com.asylan.techhub.data.model.ProductEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TechHubRepository private constructor(context: Context) {

    private val dbHelper = TechHubDatabaseHelper.getInstance(context)

    private val _products = MutableStateFlow(dbHelper.getAllProducts().ifEmpty { initialProducts })
    val allProducts: Flow<List<ProductEntity>> = _products.asStateFlow()

    private val _cartItems = MutableStateFlow(dbHelper.getCartItems())
    val cartItems: Flow<List<CartItemEntity>> = _cartItems.asStateFlow()

    private val _favoriteItems = MutableStateFlow(dbHelper.getFavorites())
    val favoriteItems: Flow<List<FavoriteEntity>> = _favoriteItems.asStateFlow()

    private val _orders = MutableStateFlow(dbHelper.getOrders())
    val orders: Flow<List<OrderEntity>> = _orders.asStateFlow()

    fun getProductById(id: Int): ProductEntity? {
        return _products.value.find { it.id == id } ?: dbHelper.getProductById(id)
    }

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> {
        val filtered = if (category == "Все") _products.value
        else _products.value.filter { it.category.equals(category, ignoreCase = true) }
        return MutableStateFlow(filtered).asStateFlow()
    }

    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        val q = query.lowercase(Locale.getDefault())
        val filtered = _products.value.filter {
            it.title.lowercase(Locale.getDefault()).contains(q) ||
            it.category.lowercase(Locale.getDefault()).contains(q)
        }
        return MutableStateFlow(filtered).asStateFlow()
    }

    suspend fun addToCart(product: ProductEntity) {
        dbHelper.insertOrUpdateCart(
            CartItemEntity(
                productId = product.id,
                title = product.title,
                price = product.price,
                imageUrl = product.imageUrl,
                quantity = 1
            )
        )
        _cartItems.value = dbHelper.getCartItems()
    }

    suspend fun updateCartQuantity(productId: Int, quantity: Int) {
        dbHelper.updateCartQuantity(productId, quantity)
        _cartItems.value = dbHelper.getCartItems()
    }

    suspend fun removeFromCart(productId: Int) {
        dbHelper.removeFromCart(productId)
        _cartItems.value = dbHelper.getCartItems()
    }

    suspend fun toggleFavorite(productId: Int) {
        val currentProd = _products.value.find { it.id == productId }
        val newFav = currentProd?.let { !it.isFavorite } ?: false

        dbHelper.updateFavorite(productId, newFav)
        if (newFav) {
            dbHelper.insertFavorite(productId)
        } else {
            dbHelper.deleteFavorite(productId)
        }

        val updatedList = _products.value.map {
            if (it.id == productId) it.copy(isFavorite = newFav) else it
        }
        _products.value = updatedList
        _favoriteItems.value = dbHelper.getFavorites()
    }

    suspend fun isFavorite(productId: Int): Boolean {
        return _products.value.find { it.id == productId }?.isFavorite ?: false
    }

    suspend fun placeOrder(items: List<CartItemEntity>, totalPrice: Double) {
        if (items.isEmpty()) return
        val summary = items.joinToString(", ") { "${it.title} x${it.quantity}" }
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val order = OrderEntity(
            itemsSummary = summary,
            totalPrice = totalPrice,
            orderDate = dateFormat.format(Date()),
            status = "Доставляется"
        )
        dbHelper.insertOrder(order)
        dbHelper.clearCart()
        _orders.value = dbHelper.getOrders()
        _cartItems.value = dbHelper.getCartItems()
    }

    suspend fun populateInitialDataIfNeeded() {
        val list = dbHelper.getAllProducts()
        if (list.isEmpty()) {
            // Already handled in SQLiteOpenHelper onCreate
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: TechHubRepository? = null

        fun getInstance(context: Context): TechHubRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = TechHubRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }

        val initialProducts = listOf(
            ProductEntity(
                id = 1,
                title = "iPhone 15 Pro Max 256GB Titanium",
                category = "Смартфоны",
                price = 599990.0,
                originalPrice = 649990.0,
                rating = 4.9f,
                reviewsCount = 128,
                imageUrl = "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=800",
                description = "Флагманский смартфон Apple в титановом корпусе с процессором A17 Pro и мощной системой камер со 5х оптическим зумом.",
                specs = "Дисплей: 6.7\" OLED 120Гц | Процессор: A17 Pro | Память: 256 ГБ | Камера: 48+12+12 МП",
                isFeatured = true
            ),
            ProductEntity(
                id = 2,
                title = "Samsung Galaxy S24 Ultra 512GB",
                category = "Смартфоны",
                price = 629990.0,
                originalPrice = 679990.0,
                rating = 4.8f,
                reviewsCount = 94,
                imageUrl = "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=800",
                description = "Смартфон с искусственным интеллектом Galaxy AI, стилусом S Pen и титановым рамкой.",
                specs = "Дисплей: 6.8\" Dynamic AMOLED 2X | Процессор: Snapdragon 8 Gen 3 | Камера: 200 МП",
                isFeatured = true
            ),
            ProductEntity(
                id = 3,
                title = "MacBook Pro 16\" M3 Max 36GB / 1TB",
                category = "Ноутбуки",
                price = 1499990.0,
                originalPrice = 1599990.0,
                rating = 5.0f,
                reviewsCount = 45,
                imageUrl = "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800",
                description = "Мощнейший ноутбук для профессионалов, работы с видео 8K и 3D-графикой.",
                specs = "Экран: 16.2\" Liquid Retina XDR | Чип: Apple M3 Max | Память: 36 ГБ ОЗУ, 1 ТБ SSD",
                isFeatured = true
            ),
            ProductEntity(
                id = 4,
                title = "ASUS ROG Zephyrus G16 OLED",
                category = "Ноутбуки",
                price = 1199990.0,
                originalPrice = 1299990.0,
                rating = 4.7f,
                reviewsCount = 38,
                imageUrl = "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=800",
                description = "Игровой ультрабук с 240Гц OLED дисплеем и видеокартой NVIDIA GeForce RTX 4080.",
                specs = "Экран: 16\" ROG Nebula OLED | Процессор: Intel Core Ultra 9 | GPU: RTX 4080",
                isFeatured = false
            ),
            ProductEntity(
                id = 5,
                title = "Sony WH-1000XM5 Wireless Headphones",
                category = "Аудио",
                price = 179990.0,
                originalPrice = 199990.0,
                rating = 4.9f,
                reviewsCount = 210,
                imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800",
                description = "Беспроводные полноразмерные наушники с премиальным шумоподавлением и качественным звуком Hi-Res.",
                specs = "Шумоподавление: HD Noise Canceling QN1 | Автономность: до 30 часов | Вес: 250 г",
                isFeatured = true
            ),
            ProductEntity(
                id = 6,
                title = "AirPods Pro (2nd Gen) USB-C",
                category = "Аудио",
                price = 119990.0,
                originalPrice = 129990.0,
                rating = 4.8f,
                reviewsCount = 340,
                imageUrl = "https://images.unsplash.com/photo-1588423771073-b8903fbb85b5?w=800",
                description = "Беспроводные наушники от Apple с кейсом MagSafe (USB-C) и адаптивным аудио.",
                specs = "Чип: Apple H2 | Активное шумоподавление | Защита: IP54 | Автономность: до 30 ч с кейсом",
                isFeatured = false
            ),
            ProductEntity(
                id = 7,
                title = "Apple Watch Series 9 GPS 45mm",
                category = "Часы",
                price = 219990.0,
                originalPrice = 239990.0,
                rating = 4.7f,
                reviewsCount = 88,
                imageUrl = "https://images.unsplash.com/photo-1510017803434-a899398421b3?w=800",
                description = "Умные часы с новым чипом S9, жестом двойного касания (Double Tap) и ярким экраном 2000 нит.",
                specs = "Корпус: Алюминий 45мм | Экран: Always-On Retina | Датчики: Пульс, ЭКГ, SpO2",
                isFeatured = true
            ),
            ProductEntity(
                id = 8,
                title = "Samsung Galaxy Watch6 Classic 47mm",
                category = "Часы",
                price = 189990.0,
                originalPrice = 209990.0,
                rating = 4.6f,
                reviewsCount = 52,
                imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800",
                description = "Классические смарт-часы с вращающимся безелем и мониторингом состава тела BioActive.",
                specs = "Дисплей: 1.5\" Super AMOLED | Безель: Вращающийся | Память: 16 ГБ | ОС: Wear OS",
                isFeatured = false
            ),
            ProductEntity(
                id = 9,
                title = "Anker 737 PowerBank 24000mAh 140W",
                category = "Аксессуары",
                price = 69990.0,
                originalPrice = 79990.0,
                rating = 4.9f,
                reviewsCount = 115,
                imageUrl = "https://images.unsplash.com/photo-1583863788434-e58a36330cf0?w=800",
                description = "Мощный внешний аккумулятор с умным экраном, заряжает ноутбуки, смартфоны и планшеты.",
                specs = "Ёмкость: 24000 мАч | Выходная мощность: 140 Вт | Порты: 2x USB-C, 1x USB-A",
                isFeatured = false
            ),
            ProductEntity(
                id = 10,
                title = "Apple MagSafe Battery Pack",
                category = "Аксессуары",
                price = 54990.0,
                originalPrice = 59990.0,
                rating = 4.5f,
                reviewsCount = 76,
                imageUrl = "https://images.unsplash.com/photo-1585338107529-13afc5f02586?w=800",
                description = "Компактный магнитный внешний аккумулятор для быстрого беспроводного заряда iPhone.",
                specs = "Совместимость: iPhone 12 и новее | Магнитное крепление MagSafe | Разъём: Lightning",
                isFeatured = false
            )
        )
    }
}
