package com.example.data.repository

import com.example.data.database.CafeDao
import com.example.data.database.CafeOrderEntity
import com.example.data.database.CheckoutNoteEntity
import com.example.data.database.MenuItemEntity
import com.example.data.database.OrderItemEntity
import com.example.data.database.TableEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CafeRepository(private val cafeDao: CafeDao) {

    val allTables: Flow<List<TableEntity>> = cafeDao.getAllTablesFlow()
    val allMenuItems: Flow<List<MenuItemEntity>> = cafeDao.getAllMenuItemsFlow()
    val allOrders: Flow<List<CafeOrderEntity>> = cafeDao.getAllOrdersFlow()

    suspend fun addOrder(order: CafeOrderEntity): Long {
        return cafeDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        cafeDao.updateOrderStatus(orderId, status)
    }

    suspend fun deleteOrder(orderId: Int) {
        cafeDao.deleteOrder(orderId)
    }

    suspend fun clearAllOrders() {
        cafeDao.clearAllOrders()
    }

    fun getOrderItemsForTable(tableId: Int): Flow<List<OrderItemEntity>> {
        return cafeDao.getOrderItemsForTableFlow(tableId)
    }

    suspend fun getOrderItemsForTableSnapshot(tableId: Int): List<OrderItemEntity> {
        return cafeDao.getOrderItemsForTable(tableId)
    }

    suspend fun updateTableStatus(tableId: Int, status: String, timeOrElapsed: String, guestCount: Int) {
        cafeDao.updateTableStatus(tableId, status, timeOrElapsed, guestCount)
    }

    suspend fun addOrderItem(orderItem: OrderItemEntity) {
        cafeDao.insertOrderItem(orderItem)
    }

    suspend fun clearOrderForTable(tableId: Int) {
        cafeDao.clearOrderForTable(tableId)
    }

    suspend fun updateMenuItemPrice(name: String, price: Double) {
        cafeDao.updateMenuItemPrice(name, price)
    }

    suspend fun addMenuItem(item: MenuItemEntity) {
        cafeDao.insertMenuItems(listOf(item))
    }

    suspend fun deleteMenuItem(name: String) {
        cafeDao.deleteMenuItem(name)
    }

    suspend fun getCheckoutNote(tableId: Int): String {
        return cafeDao.getCheckoutNote(tableId)?.notes ?: ""
    }

    suspend fun saveCheckoutNote(tableId: Int, note: String) {
        cafeDao.insertCheckoutNote(CheckoutNoteEntity(tableId, note))
    }

    suspend fun prePopulateDatabaseIfEmpty() {
        val tables = allTables.first()
        if (tables.isEmpty()) {
            // Seed 15 tables as defined in Screen 1 overview
            val seedTables = listOf(
                TableEntity(id = 1, status = "Available", timeOrElapsed = "Ready", capacity = 4),
                TableEntity(id = 2, status = "Occupied", timeOrElapsed = "45m", capacity = 4),
                TableEntity(id = 3, status = "Available", timeOrElapsed = "Ready", capacity = 4),
                TableEntity(id = 4, status = "Reserved", timeOrElapsed = "18:30", capacity = 4),
                TableEntity(id = 5, status = "Occupied", timeOrElapsed = "45m", capacity = 4),
                TableEntity(id = 6, status = "Available", timeOrElapsed = "Ready", capacity = 4),
                TableEntity(id = 7, status = "Available", timeOrElapsed = "Ready", capacity = 4),
                TableEntity(id = 8, status = "Reserved", timeOrElapsed = "18:30", capacity = 4),
                TableEntity(id = 9, status = "Occupied", timeOrElapsed = "45m", capacity = 4),
                TableEntity(id = 10, status = "Available", timeOrElapsed = "Ready", capacity = 4),
                TableEntity(id = 11, status = "Available", timeOrElapsed = "Ready", capacity = 4),
                TableEntity(id = 12, status = "Occupied", timeOrElapsed = "45m", capacity = 4),
                TableEntity(id = 13, status = "Reserved", timeOrElapsed = "18:30", capacity = 4),
                TableEntity(id = 14, status = "Available", timeOrElapsed = "Ready", capacity = 4),
                TableEntity(id = 15, status = "Available", timeOrElapsed = "Ready", capacity = 4)
            )
            cafeDao.insertTables(seedTables)
        }

        val menuItems = allMenuItems.first()
        if (menuItems.isEmpty()) {
            // Pre-populate with beautiful menu items from our screenshots
            val seedItems = listOf(
                // COFFEE CATEGORY
                MenuItemEntity(
                    name = "Flat White",
                    category = "Coffee",
                    price = 4.50,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAYahJ0peWIAw2xM1u50Mw3GIO4phTLi5WOhb5eeWj4oKzdrVa1CKfjopsOrEekctMQEJqXATLQTho1SB4ldBOk2b2Ay8xa5_YagzyvxnAhJWrIGJtAHvKpwl38AquUAoOagsCDn1t7Cb4P4ZR6z_Cq_H9nULtm5nyGSVzsHlSiLA09cEuSPrjuBZrl8J3qMmW5UkqG7BMR83g7_OFZQnsR4Q2E3AQbmLR6y8uOGFqOtY0YWcouxJ3c_y0oQ4lEbjMLfzraog6gy-0",
                    tagline = "Double shot, micro-foam",
                    isPopular = true,
                    salesCount = 58,
                    status = "Low Stock"
                ),
                MenuItemEntity(
                    name = "Iced Oat Latte",
                    category = "Coffee",
                    price = 5.25,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuC6KvnwYb7nhgW6udrKUeVtsa5TM-TdFKc-hPCT2MytxdjpZHyBC2GfAlRQqHyvONTJLoq3xf0WfRjGhyGoLUs_HaweQvC5PfckNEw51ZbNeyA-Uph-9zXouXH53pwMnV8LKeFG5v8knWt1kzWa__MKswZxrSRRoEWnaaJaOnuAkPU6EhTvUrGIi4At9vj95mHSoRcpPb_woI09OAoGAQ3mjahhWazlDMEDcFgacAzsN-c5vGYCnfu8qupqBIGx3SoOvX5L40nREu8",
                    tagline = "Gluten free, creamy finish",
                    isPopular = false,
                    salesCount = 38,
                    status = "In Stock"
                ),
                MenuItemEntity(
                    name = "Americano",
                    category = "Coffee",
                    price = 3.75,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAhJ6kSfuuYVCPZCdfQr0kFWlSBZdCwC47DlwkMCbhbJXIaBSUm4b0Ne8InyQDc-Frfv6SJVgpKbmd97ItDuul5wLu2tDGZ6ZbTWcewBN6ZJU7PIaww4Mu5w92V-PvgCL-sSTBv9cpa6rep13NYw6as6KIjCVLtgIz0pN2NYS1k85m-r4W2lXaoqmqBmAeXmtU0fgk4tqSdowZq_LLINLcoM54jpFYp0f4E3PusADSI4bdwlJ8uZKBPIiZQKeDJy74fzr1e2KNHcgg",
                    tagline = "Rich body, smooth finish",
                    isPopular = false,
                    salesCount = 42,
                    status = "In Stock"
                ),
                MenuItemEntity(
                    name = "Cortado",
                    category = "Coffee",
                    price = 4.00,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuClxdGW1uMyh1azd5_AWOy0Mba4trPbVJKORmNlFBCO52n8Ge7P1Xmyrnx8jJnrqtiXON35bhRmjkiN0EilEN1p8d-27kAaYecsv7pYWbcpyxczyRBIuUvWz6Dns82FrPpXUR7UgYCLzUJUiwPEGB2BTZdDvatfMvCr2taWEMYX8sVHfTgf07Rt7XQKsu6b_UInQ_8rJszhb6vDEPCdLIbSauSzsWc4c_tW0m8QSaqcni2G-1EPNVNO0BDx99EwD7N9DoAfZunx5BQ",
                    tagline = "Balanced 1:1 ratio",
                    isPopular = false,
                    salesCount = 14,
                    status = "In Stock"
                ),
                MenuItemEntity(
                    name = "Double Espresso",
                    category = "Coffee",
                    price = 3.50,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuA76PN8BVLEyIFugjqlYweUKK7jjY0Ip9o7zW4IH6b6ESlOO4aA-uaF2X9P-Fz2kVdpid8tZRLVg2WKzk_5mrufywMzcpgFMDwWMJOzKVlndUQwQfO9Tx-ug_wH8xpwRoQjS7lMKgn0p8WY1VgcCQWbmuOWm2ZRbTgjzi5SkU8i0TnaUCfE6UVjzWIaV3DFm3J1a9iNdseIRU_jUKahS_K3hS_Y1oNSRqHC5mnzpvH_a1ej02u0F0IV5_n_k59AejaZVh_h--GLF4E",
                    tagline = "Classic double shot espresso",
                    isPopular = true,
                    salesCount = 85,
                    status = "In Stock"
                ),
                MenuItemEntity(
                    name = "Oat Milk Latte",
                    category = "Coffee",
                    price = 5.50,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBa2x0Qtao538oLMSXGQY2TalwVxxbSMJEhkwzj64jIHOQUNnyYqLQNHZRFIRnZn7ON3y5ssIl8h_AI57RPZtA1ggmZZiv_gB1I0dMZ0fN78k-CibczcNPdC3oseGPbmAvjU8z3nxX7kL4j_UxZuEvmmX_Gn44VoE_PpGPCKBUpaUz5Jjhcf4ytXmqko9KBdzZvYPiABhkzWDGenBVeyYNabxmyZF3yAvJidr5mnX16P05-jqiLzJy2HXIbLIGSnJJwrY6gCwzqvQ4",
                    tagline = "Smooth espresso with oat milk art",
                    isPopular = true,
                    salesCount = 72,
                    status = "In Stock"
                ),
                MenuItemEntity(
                    name = "Cappuccino",
                    category = "Coffee",
                    price = 4.50,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuA76PN8BVLEyIFugjqlYweUKK7jjY0Ip9o7zW4IH6b6ESlOO4aA-uaF2X9P-Fz2kVdpid8tZRLVg2WKzk_5mrufywMzcpgFMDwWMJOzKVlndUQwQfO9Tx-ug_wH8xpwRoQjS7lMKgn0p8WY1VgcCQWbmuOWm2ZRbTgjzi5SkU8i0TnaUCfE6UVjzWIaV3DFm3J1a9iNdseIRU_jUKahS_K3hS_Y1oNSRqHC5mnzpvH_a1ej02u0F0IV5_n_k59AejaZVh_h--GLF4E",
                    tagline = "Frothy textured milk with espresso",
                    isPopular = false,
                    salesCount = 29,
                    status = "In Stock"
                ),
                MenuItemEntity(
                    name = "Pour Over (V60)",
                    category = "Coffee",
                    price = 6.00,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAhJ6kSfuuYVCPZCdfQr0kFWlSBZdCwC47DlwkMCbhbJXIaBSUm4b0Ne8InyQDc-Frfv6SJVgpKbmd97ItDuul5wLu2tDGZ6ZbTWcewBN6ZJU7PIaww4Mu5w92V-PvgCL-sSTBv9cpa6rep13NYw6as6KIjCVLtgIz0pN2NYS1k85m-r4W2lXaoqmqBmAeXmtU0fgk4tqSdowZq_LLINLcoM54jpFYp0f4E3PusADSI4bdwlJ8uZKBPIiZQKeDJy74fzr1e2KNHcgg",
                    tagline = "Single-origin filter coffee pour over",
                    isPopular = false,
                    salesCount = 18,
                    status = "In Stock"
                ),

                // PASTRIES CATEGORY
                MenuItemEntity(
                    name = "Pain au Chocolat",
                    category = "Pastries",
                    price = 4.25,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBFHntBaLYqoGLlSrVZcFH6aPdy7mkIEK1EHWftezBIJ_XiaJ3nNVKyv9bxLg6uHNX0quzYb-aJVES0-OA5rrhIk9IgBJwAedW-3e_-pHBlGlzS56FmA-aF9HbSxJUyiPEwjpMn-DZCBN87StB8M67lvvFmoxH7Autm0_C66hQ8MG9hCR8AvWtqhJx0UQEQJRvU074nfipTsNIitkxr8GF_R5jpoiPB8zZyFrm098sWpAn2prxvz4I4NjeTVJJvW-6iMWHly2DCLk8",
                    tagline = "Flaky layered chocolate croissant",
                    isPopular = true,
                    salesCount = 64,
                    status = "In Stock"
                ),

                // TEA CATEGORY
                MenuItemEntity(
                    name = "Cold Brew Tea",
                    category = "Tea",
                    price = 4.75,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuC5G78JyDYDCAfFxEWRIAJWnVFsRyoubLvoskSY2yUu5oADwl0wnqz7DrF5Zygm9SFKxR7TrsB3b5jPrVgR4ElxeKpaN4w9sub8ziwiGRFxCjpV8D5NP9Kf6SoPRbTm5LXOEw384l_KhATp7VYywdxuN2uSSpcG-113CSNySONB6-LPHXZJuvQcd_IPBfGOh3aQKFgJw4Eh11-l2_zcz3HIWMCiXXNQlTs0D1CJo9ylh6aRRVwBA5wj_bhC9KdfZl3dihrnPy6iNPM",
                    tagline = "Refreshing hibiscus cold brew",
                    isPopular = false,
                    salesCount = 58,
                    status = "In Stock"
                ),

                // MEALS / BRUNCH CATEGORY
                MenuItemEntity(
                    name = "Avocado Toast",
                    category = "Meals",
                    price = 12.00,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBFHntBaLYqoGLlSrVZcFH6aPdy7mkIEK1EHWftezBIJ_XiaJ3nNVKyv9bxLg6uHNX0quzYb-aJVES0-OA5rrhIk9IgBJwAedW-3e_-pHBlGlzS56FmA-aF9HbSxJUyiPEwjpMn-DZCBN87StB8M67lvvFmoxH7Autm0_C66hQ8MG9hCR8AvWtqhJx0UQEQJRvU074nfipTsNIitkxr8GF_R5jpoiPB8zZyFrm098sWpAn2prxvz4I4NjeTVJJvW-6iMWHly2DCLk8",
                    tagline = "Sourdough toast with avocado and seeds",
                    isPopular = false,
                    salesCount = 31,
                    status = "In Stock"
                ),
                MenuItemEntity(
                    name = "Eggs Benedict",
                    category = "Meals",
                    price = 14.50,
                    originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAYahJ0peWIAw2xM1u50Mw3GIO4phTLi5WOhb5eeWj4oKzdrVa1CKfjopsOrEekctMQEJqXATLQTho1SB4ldBOk2b2Ay8xa5_YagzyvxnAhJWrIGJtAHvKpwl38AquUAoOagsCDn1t7Cb4P4ZR6z_Cq_H9nULtm5nyGSVzsHlSiLA09cEuSPrjuBZrl8J3qMmW5UkqG7BMR83g7_OFZQnsR4Q2E3AQbmLR6y8uOGFqOtY0YWcouxJ3c_y0oQ4lEbjMLfzraog6gy-0",
                    tagline = "Two poached eggs, English muffin, hollandaise",
                    isPopular = false,
                    salesCount = 47,
                    status = "In Stock"
                )
            )
            cafeDao.insertMenuItems(seedItems)
        }

        // Add some default orders to make screens 2 & 3 pre-populated with actual logic!
        // To show "Table 14 checkout", let's seed items specifically for Table 14:
        // Caramel Macchiato: 2 x $5.50 = $11.00 (Tags: Extra Shot, Oat Milk)
        // Avocado Toast: 1 x $12.00 = $12.00 (Tag: Gluten Free Option)
        // Eggs Benedict: 2 x $14.50 = $29.00 (Tag: Extra Spinach)
        val order14 = getOrderItemsForTableSnapshot(14)
        if (order14.isEmpty()) {
            cafeDao.insertOrderItem(
                OrderItemEntity(tableId = 14, menuItemName = "Caramel Macchiato", price = 5.50, quantity = 2, notes = "Extra Shot, Oat Milk")
            )
            cafeDao.insertOrderItem(
                OrderItemEntity(tableId = 14, menuItemName = "Avocado Toast", price = 12.00, quantity = 1, notes = "Gluten Free Option")
            )
            cafeDao.insertOrderItem(
                OrderItemEntity(tableId = 14, menuItemName = "Eggs Benedict", price = 14.50, quantity = 2, notes = "Extra Spinach")
            )
            
            // Marker checkout notes for table 14
            cafeDao.insertCheckoutNote(CheckoutNoteEntity(14, ""))
        }
        
        // Also add some default order for Table 8 to showcase Menu interaction
        val order8 = getOrderItemsForTableSnapshot(8)
        if (order8.isEmpty()) {
            cafeDao.insertOrderItem(
                OrderItemEntity(tableId = 8, menuItemName = "Flat White", price = 4.50, quantity = 1, notes = "Double shot")
            )
        }

        // Prepopulate Orders for tracker
        val orders = cafeDao.getAllOrdersFlow().first()
        if (orders.isEmpty()) {
            cafeDao.insertOrder(
                CafeOrderEntity(
                    tableId = 14,
                    itemsSummary = "2x Caramel Macchiato, 1x Avocado Toast, 2x Eggs Benedict",
                    totalAmount = 52.00,
                    status = "Pending",
                    notes = "Extra hot coffees, extra spinach",
                    timestamp = System.currentTimeMillis() - 600000
                )
            )
            cafeDao.insertOrder(
                CafeOrderEntity(
                    tableId = 2,
                    itemsSummary = "2x Oat Milk Latte, 1x Pain au Chocolat",
                    totalAmount = 15.25,
                    status = "In Progress",
                    notes = "Warm pastry",
                    timestamp = System.currentTimeMillis() - 300000
                )
            )
            cafeDao.insertOrder(
                CafeOrderEntity(
                    tableId = 5,
                    itemsSummary = "1x Americano, 1x Flat White",
                    totalAmount = 8.25,
                    status = "Ready",
                    notes = "No sugar in Americano",
                    timestamp = System.currentTimeMillis() - 120000
                )
            )
            cafeDao.insertOrder(
                CafeOrderEntity(
                    tableId = 0, // Takeaway
                    itemsSummary = "1x Iced Oat Latte, 1x Cortado",
                    totalAmount = 9.25,
                    status = "Completed",
                    notes = "To go, separate bags",
                    timestamp = System.currentTimeMillis() - 900000
                )
            )
        }
    }
}
