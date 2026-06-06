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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CafeOrderEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.CafeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackerScreen(
    viewModel: CafeViewModel,
    showSnackbar: (String) -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Pending", "In Progress", "Ready", "Completed"

    // Filtered list
    val filteredOrders = remember(orders, selectedFilter) {
        when (selectedFilter) {
            "All" -> orders
            "Pending" -> orders.filter { it.status.equals("Pending", ignoreCase = true) }
            "In Progress" -> orders.filter { it.status.equals("In Progress", ignoreCase = true) }
            "Ready" -> orders.filter { it.status.equals("Ready", ignoreCase = true) }
            "Completed" -> orders.filter { it.status.equals("Completed", ignoreCase = true) }
            else -> orders
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            tint = EspressoPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Kitchen Queue",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EspressoPrimary
                        )
                    }
                },
                actions = {
                    // Simulate Order Button
                    IconButton(
                        onClick = {
                            viewModel.generateSimulatedOrder()
                            showSnackbar("Simulated incoming table/takeaway order!")
                        },
                        modifier = Modifier.testTag("simulate_order_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAlert,
                            contentDescription = "Simulate Order",
                            tint = EspressoPrimary
                        )
                    }

                    // Clear Completed Button
                    IconButton(
                        onClick = {
                            viewModel.clearAllOrders()
                            showSnackbar("Cleared kitchen order archive.")
                        },
                        modifier = Modifier.testTag("clear_orders_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear All",
                            tint = EspressoError
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EspressoSurface)
            )
        },
        containerColor = EspressoBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Screen header numbers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Real-Time Tracking",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoOnBackground
                    )
                    Text(
                        text = "${orders.filter { it.status != "Completed" }.size} active prep orders",
                        fontSize = 13.sp,
                        color = EspressoOnSurfaceVariant
                    )
                }

                // Quick Simulate Pill Action
                Button(
                    onClick = {
                        viewModel.generateSimulatedOrder()
                        showSnackbar("Created simulated kitchen order.")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EspressoPrimary,
                        contentColor = EspressoOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("simulation_cta")
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Simulate Order", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Quick Status Horizontal Chips row
            val statusFilters = listOf("All", "Pending", "In Progress", "Ready", "Completed")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(statusFilters) { status ->
                    val isSelected = status == selectedFilter
                    val count = remember(orders, status) {
                        if (status == "All") orders.size
                        else orders.count { it.status.equals(status, ignoreCase = true) }
                    }

                    Surface(
                        modifier = Modifier
                            .clickable { selectedFilter = status }
                            .testTag("order_filter_chip_$status"),
                        shape = RoundedCornerShape(9999.dp),
                        color = if (isSelected) EspressoPrimaryContainer else EspressoSurface,
                        contentColor = if (isSelected) EspressoOnPrimaryContainer else EspressoOnSurfaceVariant,
                        border = if (isSelected) null else BorderStroke(1.dp, EspressoOutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$status ($count)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Orders list
            if (filteredOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = null,
                            tint = EspressoOnSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No orders in status '$selectedFilter'",
                            color = EspressoOnSurfaceVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Submit a menu checkout or click 'Simulate Order'.",
                            color = EspressoOnSurfaceVariant.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        OrderTrackerCard(
                            order = order,
                            onProgressClick = { currentStatus ->
                                val nextStatus = when (currentStatus.lowercase()) {
                                    "pending" -> "In Progress"
                                    "in progress" -> "Ready"
                                    "ready" -> "Completed"
                                    else -> "Completed"
                                }
                                viewModel.updateOrderStatus(order.id, nextStatus)
                                showSnackbar("Order #${order.id} status is now $nextStatus!")
                            },
                            onDeleteClick = {
                                viewModel.deleteOrder(order.id)
                                showSnackbar("Removed order #${order.id} from queue.")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderTrackerCard(
    order: CafeOrderEntity,
    onProgressClick: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val statusLower = order.status.lowercase()

    // Nice thematic colors for statuses
    val (statusColor, badgeContainerColor, badgeContentColor, progressBtnText, nextActionIcon) = when (statusLower) {
        "pending" -> {
            val pendingColor = EspressoTertiaryFixed
            val pContainerColor = EspressoTertiaryFixedDim
            val pContentColor = EspressoTertiaryFixed
            val progressText = "Start Cooking"
            val icon = Icons.Default.PlayArrow
            ColorSet(pendingColor, pContainerColor, pContentColor, progressText, icon)
        }
        "in progress" -> {
            val progressColor = EspressoPrimary
            val stageContainer = EspressoPrimaryContainer
            val stageContent = EspressoOnPrimaryContainer
            val progressText = "Completed Prep"
            val icon = Icons.Default.CheckCircle
            ColorSet(progressColor, stageContainer, stageContent, progressText, icon)
        }
        "ready" -> {
            val readyColor = EspressoSurfaceDim
            val stageContainer = EspressoSurfaceDim.copy(alpha = 0.12f)
            val stageContent = EspressoSurfaceDim
            val progressText = "Deliver/Complete"
            val icon = Icons.AutoMirrored.Filled.ArrowForward
            ColorSet(readyColor, stageContainer, stageContent, progressText, icon)
        }
        else -> {
            // Completed
            val doneColor = EspressoOnSurfaceVariant
            val stageContainer = EspressoSurfaceContainerLow
            val stageContent = EspressoOnSurfaceVariant
            val progressText = ""
            val icon = Icons.Default.Check
            ColorSet(doneColor, stageContainer, stageContent, progressText, icon)
        }
    }

    // Header label text
    val originName = if (order.tableId == 0) "Takeaway Order" else "Table ${String.format("%02d", order.tableId)}"

    // Calculate elegant relative time (using mock relative for demo since we're in static container)
    val timePassedMs = System.currentTimeMillis() - order.timestamp
    val timeText = when {
        timePassedMs < 60000 -> "Just now"
        timePassedMs < 3600000 -> "${timePassedMs / 60000}m ago"
        else -> "${timePassedMs / 3600000}h ago"
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = EspressoSurface,
            contentColor = EspressoOnSurface
        ),
        border = BorderStroke(1.dp, EspressoOutline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_tracker_card_${order.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Section: Order ID, Table Reference and Placed Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EspressoPrimaryContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "#${String.format("%03d", order.id)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EspressoOnPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = originName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoOnBackground
                    )
                }

                // Place Time
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Elapsed time",
                        tint = EspressoOnSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = timeText,
                        fontSize = 11.sp,
                        color = EspressoOnSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Horizontal Separator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(EspressoOutlineVariant.copy(alpha = 0.5f))
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mid Section: Large, highly scannable summary of ordering items
            Text(
                text = order.itemsSummary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 24.sp,
                color = EspressoOnSurface,
                modifier = Modifier.fillMaxWidth()
            )

            // Order Notes
            if (order.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(EspressoBackground.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notes,
                        contentDescription = "Notes",
                        tint = EspressoTertiary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = order.notes,
                        fontSize = 12.sp,
                        color = EspressoOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Section: Metrics & Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Total price indicator
                Column {
                    Text(
                        text = "ORDER COST",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = EspressoOnSurfaceVariant
                    )
                    Text(
                        text = String.format("$%.2f", order.totalAmount),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoPrimary
                    )
                }

                // Progress state badge & action controller
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Badge Container for active status
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeContainerColor)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = order.status.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeContentColor,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Interactive progression action or delete
                    if (statusLower != "completed") {
                        Button(
                            onClick = { onProgressClick(order.status) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EspressoPrimaryContainer,
                                contentColor = EspressoOnPrimaryContainer
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            modifier = Modifier.testTag("progress_btn_${order.id}")
                        ) {
                            Icon(
                                imageVector = nextActionIcon,
                                contentDescription = progressBtnText,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = progressBtnText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        // Completed order - archive action
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EspressoSurfaceContainerLow)
                                .testTag("delete_order_btn_${order.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Archive Order",
                                tint = EspressoError.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Simple color helper set
data class ColorSet(
    val statusBorder: Color,
    val badgeContainer: Color,
    val badgeContent: Color,
    val btnText: String,
    val actionIcon: androidx.compose.ui.graphics.vector.ImageVector
)
