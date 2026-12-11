package com.asylan.techhub.data.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.asylan.techhub.data.model.CartItemEntity
import com.asylan.techhub.data.model.FavoriteEntity
import com.asylan.techhub.data.model.OrderEntity
import com.asylan.techhub.data.model.ProductEntity
import com.asylan.techhub.data.repository.TechHubRepository

class TechHubDatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE products (
                id INTEGER PRIMARY KEY,
                title TEXT,
                category TEXT,
                price REAL,
                originalPrice REAL,
                rating REAL,
                reviewsCount INTEGER,
                imageUrl TEXT,
                description TEXT,
                specs TEXT,
                isFeatured INTEGER,
                isFavorite INTEGER
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE cart_items (
                productId INTEGER PRIMARY KEY,
                title TEXT,
                price REAL,
                imageUrl TEXT,
                quantity INTEGER
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE favorites (
                productId INTEGER PRIMARY KEY
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE orders (
                orderId INTEGER PRIMARY KEY AUTOINCREMENT,
                itemsSummary TEXT,
                totalPrice REAL,
                orderDate TEXT,
                status TEXT
            )
            """
        )

        // Insert initial products
        for (product in TechHubRepository.initialProducts) {
            val values = ContentValues().apply {
                put("id", product.id)
                put("title", product.title)
                put("category", product.category)
                put("price", product.price)
                put("originalPrice", product.originalPrice)
                put("rating", product.rating)
                put("reviewsCount", product.reviewsCount)
                put("imageUrl", product.imageUrl)
                put("description", product.description)
                put("specs", product.specs)
                put("isFeatured", if (product.isFeatured) 1 else 0)
                put("isFavorite", if (product.isFavorite) 1 else 0)
            }
            db.insert("products", null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS products")
        db.execSQL("DROP TABLE IF EXISTS cart_items")
        db.execSQL("DROP TABLE IF EXISTS favorites")
        db.execSQL("DROP TABLE IF EXISTS orders")
        onCreate(db)
    }

    fun getAllProducts(): List<ProductEntity> {
        val list = mutableListOf<ProductEntity>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM products", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    ProductEntity(
                        id = it.getInt(it.getColumnIndexOrThrow("id")),
                        title = it.getString(it.getColumnIndexOrThrow("title")),
                        category = it.getString(it.getColumnIndexOrThrow("category")),
                        price = it.getDouble(it.getColumnIndexOrThrow("price")),
                        originalPrice = it.getDouble(it.getColumnIndexOrThrow("originalPrice")),
                        rating = it.getFloat(it.getColumnIndexOrThrow("rating")),
                        reviewsCount = it.getInt(it.getColumnIndexOrThrow("reviewsCount")),
                        imageUrl = it.getString(it.getColumnIndexOrThrow("imageUrl")),
                        description = it.getString(it.getColumnIndexOrThrow("description")),
                        specs = it.getString(it.getColumnIndexOrThrow("specs")),
                        isFeatured = it.getInt(it.getColumnIndexOrThrow("isFeatured")) == 1,
                        isFavorite = it.getInt(it.getColumnIndexOrThrow("isFavorite")) == 1
                    )
                )
            }
        }
        return list
    }

    fun getProductById(id: Int): ProductEntity? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM products WHERE id = ?", arrayOf(id.toString()))
        cursor.use {
            if (it.moveToFirst()) {
                return ProductEntity(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    title = it.getString(it.getColumnIndexOrThrow("title")),
                    category = it.getString(it.getColumnIndexOrThrow("category")),
                    price = it.getDouble(it.getColumnIndexOrThrow("price")),
                    originalPrice = it.getDouble(it.getColumnIndexOrThrow("originalPrice")),
                    rating = it.getFloat(it.getColumnIndexOrThrow("rating")),
                    reviewsCount = it.getInt(it.getColumnIndexOrThrow("reviewsCount")),
                    imageUrl = it.getString(it.getColumnIndexOrThrow("imageUrl")),
                    description = it.getString(it.getColumnIndexOrThrow("description")),
                    specs = it.getString(it.getColumnIndexOrThrow("specs")),
                    isFeatured = it.getInt(it.getColumnIndexOrThrow("isFeatured")) == 1,
                    isFavorite = it.getInt(it.getColumnIndexOrThrow("isFavorite")) == 1
                )
            }
        }
        return null
    }

    fun updateFavorite(id: Int, isFavorite: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("isFavorite", if (isFavorite) 1 else 0)
        }
        db.update("products", values, "id = ?", arrayOf(id.toString()))
    }

    fun getCartItems(): List<CartItemEntity> {
        val list = mutableListOf<CartItemEntity>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM cart_items", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    CartItemEntity(
                        productId = it.getInt(it.getColumnIndexOrThrow("productId")),
                        title = it.getString(it.getColumnIndexOrThrow("title")),
                        price = it.getDouble(it.getColumnIndexOrThrow("price")),
                        imageUrl = it.getString(it.getColumnIndexOrThrow("imageUrl")),
                        quantity = it.getInt(it.getColumnIndexOrThrow("quantity"))
                    )
                )
            }
        }
        return list
    }

    fun insertOrUpdateCart(item: CartItemEntity) {
        val db = writableDatabase
        val cursor = db.rawQuery("SELECT quantity FROM cart_items WHERE productId = ?", arrayOf(item.productId.toString()))
        cursor.use {
            if (it.moveToFirst()) {
                val currentQty = it.getInt(0)
                val newQty = currentQty + item.quantity
                val values = ContentValues().apply { put("quantity", newQty) }
                db.update("cart_items", values, "productId = ?", arrayOf(item.productId.toString()))
            } else {
                val values = ContentValues().apply {
                    put("productId", item.productId)
                    put("title", item.title)
                    put("price", item.price)
                    put("imageUrl", item.imageUrl)
                    put("quantity", item.quantity)
                }
                db.insert("cart_items", null, values)
            }
        }
    }

    fun updateCartQuantity(productId: Int, quantity: Int) {
        val db = writableDatabase
        if (quantity <= 0) {
            db.delete("cart_items", "productId = ?", arrayOf(productId.toString()))
        } else {
            val values = ContentValues().apply { put("quantity", quantity) }
            db.update("cart_items", values, "productId = ?", arrayOf(productId.toString()))
        }
    }

    fun removeFromCart(productId: Int) {
        val db = writableDatabase
        db.delete("cart_items", "productId = ?", arrayOf(productId.toString()))
    }

    fun clearCart() {
        val db = writableDatabase
        db.delete("cart_items", null, null)
    }

    fun getFavorites(): List<FavoriteEntity> {
        val list = mutableListOf<FavoriteEntity>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM favorites", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(FavoriteEntity(it.getInt(it.getColumnIndexOrThrow("productId"))))
            }
        }
        return list
    }

    fun insertFavorite(productId: Int) {
        val db = writableDatabase
        val values = ContentValues().apply { put("productId", productId) }
        db.insertWithOnConflict("favorites", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteFavorite(productId: Int) {
        val db = writableDatabase
        db.delete("favorites", "productId = ?", arrayOf(productId.toString()))
    }

    fun getOrders(): List<OrderEntity> {
        val list = mutableListOf<OrderEntity>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM orders ORDER BY orderId DESC", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    OrderEntity(
                        orderId = it.getInt(it.getColumnIndexOrThrow("orderId")),
                        itemsSummary = it.getString(it.getColumnIndexOrThrow("itemsSummary")),
                        totalPrice = it.getDouble(it.getColumnIndexOrThrow("totalPrice")),
                        orderDate = it.getString(it.getColumnIndexOrThrow("orderDate")),
                        status = it.getString(it.getColumnIndexOrThrow("status"))
                    )
                )
            }
        }
        return list
    }

    fun insertOrder(order: OrderEntity) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("itemsSummary", order.itemsSummary)
            put("totalPrice", order.totalPrice)
            put("orderDate", order.orderDate)
            put("status", order.status)
        }
        db.insert("orders", null, values)
    }

    companion object {
        private const val DATABASE_NAME = "techhub.db"
        private const val DATABASE_VERSION = 1

        @Volatile
        private var INSTANCE: TechHubDatabaseHelper? = null

        fun getInstance(context: Context): TechHubDatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                val instance = TechHubDatabaseHelper(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
