package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.database.MenuItemEntity
import com.example.data.database.OrderItemEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.CafeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDetailScreen(
    viewModel: CafeViewModel,
    showSnackbar: (String) -> Unit
) {
    val selectedTableId by viewModel.selectedTableId.collectAsState()
    val tableList by viewModel.tables.collectAsState()
    val activeCategory by viewModel.selectedCategory.collectAsState()
    val menuItems by viewModel.menuItems.collectAsState()
    val activeOrder by viewModel.activeOrderItems.collectAsState()

    var showBasketDialog by remember { mutableStateOf(false) }

    val activeTable = tableList.find { it.id == selectedTableId }
    val activeTableName = activeTable?.let {
        "Table ${String.format("%02d", it.id)} — " + if (it.id == 8) "Outdoor" else if (it.id % 2 == 0) "Inside Booth" else "Windows"
    } ?: "Table ${String.format("%02d", selectedTableId)}"

    val filteredItems = menuItems.filter {
        it.category.lowercase() == activeCategory.lowercase()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            MenuAppBar()
        },
        containerColor = EspressoBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 145.dp) // Leave generous space for bottom Estimate Card & Nav height
            ) {
                // Table / Active Order Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "ACTIVE ORDER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = EspressoSecondary
                        )
                        Text(
                            text = activeTableName,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = EspressoOnBackground
                        )
                    }

                    // Guest Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9999.dp))
                            .background(EspressoSurfaceContainerHigh)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = EspressoPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${activeTable?.guestCount ?: 4} guests",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EspressoPrimary
                        )
                    }
                }

                // sticky-like categories tabs row
                CategoryTabs(
                    activeCategory = activeCategory,
                    onCategorySelected = { viewModel.selectCategory(it) }
                )

                // Menu items list
                if (filteredItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No items available in this category.",
                            color = EspressoOnSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(filteredItems, key = { it.name }) { item ->
                            MenuItemCard(
                                item = item,
                                onAddClick = {
                                    viewModel.addItemToOrder(item)
                                    showSnackbar("${item.name} added to order.")
                                }
                            )
                        }
                    }
                }
            }

            // Floating Estimate Panel positioned above navigation
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 0.dp) // Renders flush above standard bottom nav bar
            ) {
                OrderEstimatePanel(
                    activeOrder = activeOrder,
                    onViewBasket = { showBasketDialog = true },
                    onSendToKitchen = {
                        viewModel.submitOrderToKitchen(selectedTableId)
                        showSnackbar("Order successfully sent to kitchen display queue!")
                    }
                )
            }
        }
    }

    // Interactive Basket Details Dialog
    if (showBasketDialog) {
        BasketDialog(
            activeOrder = activeOrder,
            onDismiss = { showBasketDialog = false },
            onIncrement = { orderItem ->
                // Simulate menu entity translation
                val mItem = menuItems.find { it.name == orderItem.menuItemName }
                if (mItem != null) viewModel.addItemToOrder(mItem)
            },
            onDecrement = { orderItem ->
                viewModel.removeItemFromOrder(orderItem)
            },
            onClear = {
                viewModel.clearOrderForTable(selectedTableId)
                showSnackbar("Order cleared.")
                showBasketDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuAppBar() {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Coffee,
                    contentDescription = null,
                    tint = EspressoPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Espresso Operations",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EspressoPrimary
                )
            }
        },
        actions = {
            IconButton(
                onClick = {},
                modifier = Modifier.testTag("search_icon_button")
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search Menu", tint = EspressoOnSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(EspressoPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "JD",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = EspressoOnPrimaryContainer
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = EspressoSurface)
    )
}

@Composable
fun CategoryTabs(
    activeCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf("Coffee", "Tea", "Snacks", "Desserts", "Meals")

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(EspressoBackground)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(categories) { category ->
            val isSelected = category == activeCategory
            Surface(
                modifier = Modifier
                    .clickable { onCategorySelected(category) }
                    .testTag("category_tab_$category"),
                shape = RoundedCornerShape(9999.dp),
                color = if (isSelected) EspressoPrimaryContainer else EspressoSurfaceContainerLow,
                contentColor = if (isSelected) EspressoOnPrimaryContainer else EspressoOnSurfaceVariant,
                border = if (isSelected) null else BorderStroke(1.dp, EspressoOutlineVariant.copy(alpha = 0.5f))
            ) {
                Text(
                    text = category,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun MenuItemCard(
    item: MenuItemEntity,
    onAddClick: () -> Unit
) {
    Card(
        border = BorderStroke(1.dp, EspressoPrimary.copy(alpha = 0.08f)),
        colors = CardDefaults.cardColors(
            containerColor = EspressoSurfaceContainerLowest,
            contentColor = EspressoOnSurface
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("menu_item_row_${item.name}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.originalImageUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(EspressoSurfaceContainer)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(80.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = item.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.tagline,
                        fontSize = 13.sp,
                        color = EspressoOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format("$%.2f", item.price),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoPrimary
                    )

                    Button(
                        onClick = onAddClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EspressoPrimary,
                            contentColor = EspressoOnPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("add_item_btn_${item.name}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add to Order",
                            tint = EspressoOnPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderEstimatePanel(
    activeOrder: List<OrderItemEntity>,
    onViewBasket: () -> Unit,
    onSendToKitchen: () -> Unit
) {
    val totalItems = activeOrder.sumOf { it.quantity }
    val totalEstimate = activeOrder.sumOf { it.price * it.quantity }

    Card(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = EspressoSurfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_estimate_panel")
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Summary metrics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(EspressoPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$totalItems",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EspressoOnPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Items added",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoOnSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TOTAL ESTIMATE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = EspressoSecondary
                    )
                    Text(
                        text = String.format("$%.2f", totalEstimate),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoPrimary
                    )
                }
            }

            // Split Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onViewBasket,
                    border = BorderStroke(1.dp, EspressoPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = EspressoPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("view_basket_button")
                ) {
                    Text(text = "View Basket", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = onSendToKitchen,
                    enabled = totalItems > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EspressoTertiaryContainer,
                        contentColor = EspressoOnTertiaryContainer
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("send_to_kitchen_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Send to Kitchen", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun BasketDialog(
    activeOrder: List<OrderItemEntity>,
    onDismiss: () -> Unit,
    onIncrement: (OrderItemEntity) -> Unit,
    onDecrement: (OrderItemEntity) -> Unit,
    onClear: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Basket Summary", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
        },
        text = {
            if (activeOrder.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                    Text(text = "Your basket is empty.", color = EspressoOnSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(activeOrder) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.menuItemName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = String.format("$%.2f each", item.price),
                                    fontSize = 11.sp,
                                    color = EspressoOnSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onDecrement(item) }) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = EspressoError)
                                }
                                Text(
                                    text = "${item.quantity}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(onClick = { onIncrement(item) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = EspressoTertiaryFixedDim)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = EspressoPrimary)
            ) {
                Text(text = "Close")
            }
        },
        dismissButton = {
            if (activeOrder.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text(text = "Clear All", color = EspressoError)
                }
            }
        }
    )
}
