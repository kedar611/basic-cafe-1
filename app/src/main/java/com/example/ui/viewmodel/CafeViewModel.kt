package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.database.CafeDatabase
import com.example.data.database.CafeOrderEntity
import com.example.data.database.MenuItemEntity
import com.example.data.database.OrderItemEntity
import com.example.data.database.TableEntity
import com.example.data.repository.CafeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CafeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = Room.databaseBuilder(
        application,
        CafeDatabase::class.java,
        "cafe_operations_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = CafeRepository(database.cafeDao())

    // All Tables
    val tables: StateFlow<List<TableEntity>> = repository.allTables
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // All Menu Items
    val menuItems: StateFlow<List<MenuItemEntity>> = repository.allMenuItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Real-Time Orders Queue
    val orders: StateFlow<List<CafeOrderEntity>> = repository.allOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filters & Selections
    val tableFilter = MutableStateFlow("All") // "All", "Available", "Occupied", "Reserved"
    val selectedTableId = MutableStateFlow(8) // Default to Table 8 as shown in Screen 2
    val selectedCategory = MutableStateFlow("Coffee") // "Coffee", "Tea", "Snacks", "Desserts", "Meals"
    val adminFilter = MutableStateFlow("Beverages") // "Beverages", "Pastries", "Lunch"

    // UI state flows combined with filters
    val filteredTables: StateFlow<List<TableEntity>> = combine(tables, tableFilter) { list, filter ->
        when (filter) {
            "All" -> list
            "Available" -> list.filter { it.status.lowercase() == "available" }
            "Occupied" -> list.filter { it.status.lowercase() == "occupied" }
            "Reserved" -> list.filter { it.status.lowercase() == "reserved" }
            else -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active order items for targeted table (re-evaluates automatically when selectedTableId changes)
    val activeOrderItems: StateFlow<List<OrderItemEntity>> = selectedTableId
        .flatMapLatest { tableId ->
            repository.getOrderItemsForTable(tableId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Checkout Staff note
    val checkoutNote = MutableStateFlow("")
    val isCheckoutProcessing = MutableStateFlow(false)
    val checkoutSuccessMsg = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.prePopulateDatabaseIfEmpty()
            // Pull the latest checkout note for the default checkout table if available
            loadCheckoutNoteForTable(selectedTableId.value)
        }
    }

    // Actions
    fun setTableFilter(filter: String) {
        tableFilter.value = filter
    }

    fun selectCategory(category: String) {
        selectedCategory.value = category
    }

    fun selectAdminCategory(category: String) {
        adminFilter.value = category
    }

    fun selectTable(tableId: Int) {
        selectedTableId.value = tableId
        loadCheckoutNoteForTable(tableId)
    }

    fun loadCheckoutNoteForTable(tableId: Int) {
        viewModelScope.launch {
            checkoutNote.value = repository.getCheckoutNote(tableId)
        }
    }

    fun updateCheckoutNote(note: String) {
        checkoutNote.value = note
        viewModelScope.launch {
            repository.saveCheckoutNote(selectedTableId.value, note)
        }
    }

    fun addItemToOrder(menuItem: MenuItemEntity) {
        viewModelScope.launch {
            val tableId = selectedTableId.value
            val existing = repository.getOrderItemsForTableSnapshot(tableId)
                .find { it.menuItemName == menuItem.name }

            if (existing != null) {
                repository.addOrderItem(
                    existing.copy(quantity = existing.quantity + 1)
                )
            } else {
                repository.addOrderItem(
                    OrderItemEntity(
                        tableId = tableId,
                        menuItemName = menuItem.name,
                        price = menuItem.price,
                        quantity = 1,
                        notes = menuItem.tagline
                    )
                )
            }
            
            // Mark table occupied if it was available on order addition
            val table = database.cafeDao().getTableById(tableId)
            if (table != null && table.status.lowercase() == "available") {
                repository.updateTableStatus(tableId, "Occupied", "5m", 1)
            }
        }
    }

    fun removeItemFromOrder(orderItem: OrderItemEntity) {
        viewModelScope.launch {
            if (orderItem.quantity > 1) {
                repository.addOrderItem(
                    orderItem.copy(quantity = orderItem.quantity - 1)
                )
            } else {
                // Technically delete, but let's just clear for simplcity or remove check
                database.cafeDao().clearOrderForTable(orderItem.tableId)
                val snapshot = repository.getOrderItemsForTableSnapshot(orderItem.tableId)
                snapshot.filter { it.menuItemName != orderItem.menuItemName }.forEach {
                    repository.addOrderItem(it)
                }
            }
        }
    }

    fun completeCheckout(tableId: Int) {
        viewModelScope.launch {
            isCheckoutProcessing.value = true
            kotlinx.coroutines.delay(1200) // Micro-interaction simulated latency
            
            // Clear order items for table
            repository.clearOrderForTable(tableId)
            
            // Free table status in DB
            repository.updateTableStatus(tableId, "Available", "Ready", 0)
            
            // Clear checkout notes
            repository.saveCheckoutNote(tableId, "")
            checkoutNote.value = ""
            
            isCheckoutProcessing.value = false
            checkoutSuccessMsg.value = "Payment Success! Table $tableId is now vacant."
        }
    }

    fun clearOrderForTable(tableId: Int) {
        viewModelScope.launch {
            repository.clearOrderForTable(tableId)
        }
    }

    fun resetCheckoutSuccess() {
        checkoutSuccessMsg.value = null
    }

    // Admin Operations
    fun updateMenuItemPrice(name: String, price: Double) {
        viewModelScope.launch {
            repository.updateMenuItemPrice(name, price)
        }
    }

    fun addMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.addMenuItem(item)
        }
    }

    fun deleteMenuItem(name: String) {
        viewModelScope.launch {
            repository.deleteMenuItem(name)
        }
    }

    fun combineTablesMock(msgObserver: (String) -> Unit) {
        viewModelScope.launch {
            msgObserver("Combining Reserved Table 4 and Table 8 successfully!")
        }
    }

    fun addNewTableMock() {
        viewModelScope.launch {
            val size = tables.value.size
            val newId = size + 1
            database.cafeDao().insertTables(
                listOf(
                    TableEntity(id = newId, status = "Available", timeOrElapsed = "Ready")
                )
            )
        }
    }

    // Real-time tracking operations
    fun updateOrderStatus(orderId: Int, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
        }
    }

    fun deleteOrder(orderId: Int) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
        }
    }

    fun clearAllOrders() {
        viewModelScope.launch {
            repository.clearAllOrders()
        }
    }

    fun submitOrderToKitchen(tableId: Int) {
        viewModelScope.launch {
            val activeItems = repository.getOrderItemsForTableSnapshot(tableId)
            if (activeItems.isNotEmpty()) {
                val summary = activeItems.joinToString(", ") { "${it.quantity}x ${it.menuItemName}" }
                val total = activeItems.sumOf { it.price * it.quantity }
                val notes = activeItems.mapNotNull { it.notes.takeIf { n -> n.isNotBlank() } }.joinToString("; ")
                
                repository.addOrder(
                    CafeOrderEntity(
                        tableId = tableId,
                        itemsSummary = summary,
                        totalAmount = total,
                        status = "Pending",
                        notes = notes,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun generateSimulatedOrder() {
        viewModelScope.launch {
            val menu = menuItems.value
            if (menu.isNotEmpty()) {
                val tablesList = tables.value
                val randomTable = if (tablesList.isNotEmpty()) {
                    val occupied = tablesList.filter { it.status.lowercase() == "occupied" }
                    if (occupied.isNotEmpty()) occupied.random().id else (1..15).random()
                } else {
                    (1..15).random()
                }

                // Pick a few random items
                val count = (1..3).random()
                val items = List(count) { menu.random() }
                val summary = items.groupBy { it.name }.map { (name, list) ->
                    "${list.size}x $name"
                }.joinToString(", ")
                val total = items.sumOf { it.price }
                
                val orderNotes = listOf(
                    "Extra hot", "With raw sugar", "Ice on the side", "Quick prep please", "Double cup", "No ice"
                ).random()

                repository.addOrder(
                    CafeOrderEntity(
                        tableId = if (Math.random() > 0.35) randomTable else 0, // 0 indicates Takeaway
                        itemsSummary = summary,
                        totalAmount = total,
                        status = "Pending",
                        notes = orderNotes,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }
}
