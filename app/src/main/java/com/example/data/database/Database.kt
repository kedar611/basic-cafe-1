package com.example.data.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cafe_tables")
data class TableEntity(
    @PrimaryKey val id: Int,
    val capacity: Int = 4,
    val status: String, // "Available", "Occupied", "Reserved"
    val timeOrElapsed: String, // "Ready", "45m", "18:30"
    val guestCount: Int = 4,
    val serverName: String = "Alex Johnson"
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val name: String,
    val category: String, // "Coffee", "Tea", "Snacks", "Desserts", "Meals", "Pastries"
    val price: Double,
    val originalImageUrl: String,
    val tagline: String,
    val isPopular: Boolean = false,
    val salesCount: Int = 0,
    val status: String = "In Stock" // "In Stock", "Low Stock"
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tableId: Int,
    val menuItemName: String,
    val price: Double,
    val quantity: Int,
    val notes: String = ""
)

@Entity(tableName = "checkout_notes")
data class CheckoutNoteEntity(
    @PrimaryKey val tableId: Int,
    val notes: String
)

@Entity(tableName = "cafe_orders")
data class CafeOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tableId: Int, // 0 for Takeaway
    val itemsSummary: String,
    val totalAmount: Double,
    val status: String, // "Pending", "In Progress", "Ready", "Completed"
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface CafeDao {
    // Tables
    @Query("SELECT * FROM cafe_tables ORDER BY id ASC")
    fun getAllTablesFlow(): Flow<List<TableEntity>>

    @Query("SELECT * FROM cafe_tables WHERE id = :tableId")
    suspend fun getTableById(tableId: Int): TableEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTables(tables: List<TableEntity>)

    @Query("UPDATE cafe_tables SET status = :status, timeOrElapsed = :timeOrElapsed, guestCount = :guestCount WHERE id = :tableId")
    suspend fun updateTableStatus(tableId: Int, status: String, timeOrElapsed: String, guestCount: Int)

    // Menu Items
    @Query("SELECT * FROM menu_items ORDER BY name ASC")
    fun getAllMenuItemsFlow(): Flow<List<MenuItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Query("UPDATE menu_items SET price = :newPrice WHERE name = :name")
    suspend fun updateMenuItemPrice(name: String, newPrice: Double)

    @Query("DELETE FROM menu_items WHERE name = :name")
    suspend fun deleteMenuItem(name: String)

    // Order Items
    @Query("SELECT * FROM order_items WHERE tableId = :tableId")
    fun getOrderItemsForTableFlow(tableId: Int): Flow<List<OrderItemEntity>>

    @Query("SELECT * FROM order_items WHERE tableId = :tableId")
    suspend fun getOrderItemsForTable(tableId: Int): List<OrderItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItem(orderItem: OrderItemEntity)

    @Query("DELETE FROM order_items WHERE tableId = :tableId")
    suspend fun clearOrderForTable(tableId: Int)

    // Checkout Notes
    @Query("SELECT * FROM checkout_notes WHERE tableId = :tableId")
    suspend fun getCheckoutNote(tableId: Int): CheckoutNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckoutNote(note: CheckoutNoteEntity)

    // Cafe Orders
    @Query("SELECT * FROM cafe_orders ORDER BY timestamp DESC")
    fun getAllOrdersFlow(): Flow<List<CafeOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: CafeOrderEntity): Long

    @Query("UPDATE cafe_orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Int, status: String)

    @Query("DELETE FROM cafe_orders WHERE id = :orderId")
    suspend fun deleteOrder(orderId: Int)

    @Query("DELETE FROM cafe_orders")
    suspend fun clearAllOrders()
}

@Database(
    entities = [
        TableEntity::class,
        MenuItemEntity::class,
        OrderItemEntity::class,
        CheckoutNoteEntity::class,
        CafeOrderEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CafeDatabase : RoomDatabase() {
    abstract fun cafeDao(): CafeDao
}
