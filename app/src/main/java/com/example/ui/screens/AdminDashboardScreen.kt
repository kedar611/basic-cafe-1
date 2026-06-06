package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.database.MenuItemEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.CafeViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: CafeViewModel,
    showSnackbar: (String) -> Unit
) {
    val allItems by viewModel.menuItems.collectAsState()
    val adminActiveCategory by viewModel.adminFilter.collectAsState()

    var showNewItemDialog by remember { mutableStateOf(false) }
    var itemToEditPrice by remember { mutableStateOf<MenuItemEntity?>(null) }
    var editPriceString by remember { mutableStateOf("") }

    val adminFilteredItems = allItems.filter {
        val cat = it.category.lowercase()
        if (adminActiveCategory.lowercase() == "beverages") {
            cat == "coffee" || cat == "tea"
        } else {
            cat == adminActiveCategory.lowercase()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AdminAppBar()
        },
        containerColor = EspressoBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp)
        ) {
            // Analytics Stats Grid Row
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = 2
                ) {
                    StatCard(
                        title = "Daily Revenue",
                        value = "$4,285.50",
                        badgeText = "+12%",
                        badgeColor = EspressoOnTertiaryContainer,
                        badgeBg = EspressoTertiaryFixed,
                        icon = Icons.Default.Payments,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Orders Today",
                        value = "218",
                        badgeText = "+8%",
                        badgeColor = EspressoPrimary,
                        badgeBg = EspressoPrimaryFixed,
                        icon = Icons.Default.ShoppingCart,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = 2
                ) {
                    StatCard(
                        title = "Active Staff",
                        value = "12 / 15",
                        badgeText = "Active",
                        badgeColor = EspressoOnSecondaryContainer,
                        badgeBg = EspressoSecondaryFixed,
                        icon = Icons.Default.Groups,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Avg. Table Time",
                        value = "34 min",
                        badgeText = "-2m",
                        badgeColor = EspressoOnTertiaryContainer,
                        badgeBg = EspressoTertiaryFixed,
                        icon = Icons.Default.Timer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Popular Items Bento Section
            item {
                Card(
                    border = BorderStroke(1.dp, EspressoPrimary.copy(alpha = 0.08f)),
                    colors = CardDefaults.cardColors(containerColor = EspressoSurfaceContainerLowest),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Most Popular Items", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
                            TextButton(onClick = { showSnackbar("Opening full analytics reports...") }) {
                                Text(text = "Full Report", color = EspressoPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Render top popular items dynamically or seed
                        val populars = allItems.filter { it.isPopular }.sortedByDescending { it.salesCount }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            populars.take(4).forEach { popItem ->
                                PopularItemRow(popItem)
                            }
                        }
                    }
                }
            }

            // Active Staff Bento Section
            item {
                Card(
                    border = BorderStroke(1.dp, EspressoPrimary.copy(alpha = 0.08f)),
                    colors = CardDefaults.cardColors(containerColor = EspressoSurfaceContainerLowest),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Active Staff", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
                        Spacer(modifier = Modifier.height(12.dp))

                        val staffList = listOf(
                            StaffMember("Marco Rossi", "Head Barista", "https://lh3.googleusercontent.com/aida-public/AB6AXuAiyuy0vizuGh4D611k4uibwR9ErQ-uWrywEuGcF0BCCkTY-sEHaqUue6wZCnbP2nYJeCLbLI5X6T5LoxoHkh4F3Wzr0B5pqLoH7LvoQuyt9BMbHCdFiSRZ0nWY5lhaTOTZWGdQRYc8HSN-SvBdPHfFvddo3I_TdwkRktBp_q_HPDCEkjlBMdkEBRXUhL9fQ-_Dauod60Hq6Cpb6VZIlduqIElQAg91vWbEvORto0WDx43bASYOkKkOM2WBMRuAJqy4_9mdoCZX7yw"),
                            StaffMember("Elena Smith", "Floor Lead", "https://lh3.googleusercontent.com/aida-public/AB6AXuAz9_LlXbi3cEDfc3kOpujtnMUcGC2CIvPVLIi_Gch3sU64SOKAmZecuGlQOLrPX2r8MVUHHQ7jr9tURGkBplez3IL7juKX2n5-tOds2poM9wJqXZBrFK7_GJpoOSZTAuqMdRq9dAs8sPaaPsmrx_RegQxbasIxW6ZO0Lntqa7ouqQLer4opsfzcmpUQPzRxuM7mjXGl71SaWY4Az_Db65VtATzeHPN4UzQjcTuMG3A0ge_j4VzzAZry0SSH1bBjsDpzXEMOHS3mcE"),
                            StaffMember("James Wilson", "Server", "https://lh3.googleusercontent.com/aida-public/AB6AXuDl-LrGXZg3wlUMV16Wq2qsTUxpTvY7rrSturDSo8a-t22sX75Qbjy55advUzZu9zhBVuwGxX1nzGlK2j2kDzVYZxbNgWC3JxFgTwjUhVgmJsnnYPSFyOiA_uCdDg8srAEN-_sbxws0fiF6UfkMetKtwmviGvUkce9MmL4YKid7d8pmWf-EmkBcauPK_sAsgFY5G7_Wwaas7u4RtdIXmyXT3zk_9BRvH4Tm5NhuqHx38sXCSH3PXVjloIMZtZQW7SWnZyx3a0kHBFQ"),
                            StaffMember("Sarah Connor", "Barista", "https://lh3.googleusercontent.com/aida-public/AB6AXuBMAO3DC-AAnN0QGuD8RTzYtch-3UqNnKtkLe9aehzlxL-CHGs3xtTlkzd1qad7I_8LsYeJJK32vT4RIsu_gQfCO4kjdkRV9_tyR9_MqQxyqTFHllEa4F9z3g_-wqeaAWcxGsDz23FTAp7f8gdSI3JAzxdGtqPExjwvi70gx3crWDpBTGpCZdAVTOzY7BChZXi-J6bpmrwswjor2En5WMpW9LcElWT_FmYEZT4VdhsF75rcQ8VxlMU_s7vPqIMi4jdzKyQd3xCQ4D8")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            staffList.forEach { staff ->
                                StaffItemRow(staff, onChatClick = { showSnackbar("Opening chat thread with ${staff.name}...") })
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = { showSnackbar("Opening shift roster sheets...") },
                            border = BorderStroke(1.dp, EspressoOutline),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EspressoPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("manage_roster_button")
                        ) {
                            Text(text = "Manage Roster", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Menu Management Bento (Editable table CRUD)
            item {
                Card(
                    border = BorderStroke(1.dp, EspressoPrimary.copy(alpha = 0.08f)),
                    colors = CardDefaults.cardColors(containerColor = EspressoSurfaceContainerLowest),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(text = "Menu Management", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
                                Text(text = "Edit pricing, availability, and item details.", fontSize = 12.sp, color = EspressoOnSurfaceVariant)
                            }

                            Button(
                                onClick = { showNewItemDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EspressoPrimary,
                                    contentColor = EspressoOnPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .testTag("admin_add_menu_item_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "New Item", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Menu categories selector tabs
                        AdminCategoryTabs(
                            activeFilter = adminActiveCategory,
                            onFilterSelected = { viewModel.selectAdminCategory(it) }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive Table Items Row
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            adminFilteredItems.forEach { mItem ->
                                AdminMenuTableItem(
                                    item = mItem,
                                    onEditPriceClick = {
                                        itemToEditPrice = mItem
                                        editPriceString = String.format("%.2f", mItem.price)
                                    },
                                    onDeleteClick = {
                                        viewModel.deleteMenuItem(mItem.name)
                                        showSnackbar("Deleted ${mItem.name} successfully.")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Add New Item popups
    if (showNewItemDialog) {
        AddNewItemDialog(
            onDismiss = { showNewItemDialog = false },
            onSubmit = { name, category, price, tagline ->
                viewModel.addMenuItem(
                    MenuItemEntity(
                        name = name,
                        category = category,
                        price = price,
                        originalImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAYahJ0peWIAw2xM1u50Mw3GIO4phTLi5WOhb5eeWj4oKzdrVa1CKfjopsOrEekctMQEJqXATLQTho1SB4ldBOk2b2Ay8xa5_YagzyvxnAhJWrIGJtAHvKpwl38AquUAoOagsCDn1t7Cb4P4ZR6z_Cq_H9nULtm5nyGSVzsHlSiLA09cEuSPrjuBZrl8J3qMmW5UkqG7BMR83g7_OFZQnsR4Q2E3AQbmLR6y8uOGFqOtY0YWcouxJ3c_y0oQ4lEbjMLfzraog6gy-0",
                        tagline = tagline,
                        isPopular = false
                    )
                )
                showSnackbar("Successfully added $name to POS.")
                showNewItemDialog = false
            }
        )
    }

    // Inline price modification popup
    if (itemToEditPrice != null) {
        AlertDialog(
            onDismissRequest = { itemToEditPrice = null },
            title = {
                Text(text = "Edit Price: ${itemToEditPrice?.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
            },
            text = {
                OutlinedTextField(
                    value = editPriceString,
                    onValueChange = { editPriceString = it },
                    label = { Text("Price ($)") },
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EspressoPrimary,
                        unfocusedBorderColor = EspressoOutlineVariant
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val dPrice = editPriceString.toDoubleOrNull()
                        val item = itemToEditPrice
                        if (dPrice != null && item != null) {
                            viewModel.updateMenuItemPrice(item.name, dPrice)
                            showSnackbar("Updated ${item.name} price to " + String.format("$%.2f", dPrice))
                        } else {
                            showSnackbar("Invalid price amount.")
                        }
                        itemToEditPrice = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EspressoPrimary)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToEditPrice = null }) {
                    Text("Cancel", color = EspressoError)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAppBar() {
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
            IconButton(onClick = {}) {
                Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = EspressoOnSurfaceVariant)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDmhiviWkr4I6JaCKViv651NBDa2jn4QJLM1fERwLE1jTYXRNqu4v5L67C5klrlJt1yVM36f9xcRa9cYtdXURPa-1W5p7ZOJudo_PO3RNDVeTudflHtWsSn_YJBhiOdCtcuE2wQ-kOuhT4GoJv-5DdZ5rLtYI2OUcKVTkhezmN-XuG3l0HgrzTeUFGLb6YGnWfZ4zbIF4R0CJeMxl_j3YQZqUnMmq6QuYs2YCzrTSKeEoOYoRG3aaBdROInStzy7P-RZ3OsOULgGOQ",
                    contentDescription = "Manager Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(EspressoSurfaceContainerHigh)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Cafe Manager", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = EspressoSurfaceContainerLow)
    )
}

@Composable
fun StatCard(
    title: String,
    value: String,
    badgeText: String,
    badgeColor: Color,
    badgeBg: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        border = BorderStroke(1.dp, EspressoPrimary.copy(alpha = 0.08f)),
        colors = CardDefaults.cardColors(containerColor = EspressoSurfaceContainerLowest),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.testTag("stat_card_$title")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Symmetrical square pill for analytics icons
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg.copy(alpha = 0.4f))
                        .padding(6.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = EspressoPrimary)
                }

                // Analytics badge metrics
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = badgeText, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontSize = 12.sp, color = EspressoOnSurfaceVariant)
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
        }
    }
}

@Composable
fun PopularItemRow(
    item: MenuItemEntity
) {
    val progress = item.salesCount / 100f // Relative to max sales approx 100

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(EspressoSurfaceContainer.copy(alpha = 0.3f))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = item.originalImageUrl,
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(EspressoSurfaceContainerHigh)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
            // Relative popularity slider progress bar
            LinearProgressIndicator(
                progress = { progress },
                trackColor = EspressoOutlineVariant,
                color = EspressoPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
            Text(text = "${item.salesCount} orders · " + String.format("$%.2f", item.price), fontSize = 11.sp, color = EspressoOnSurfaceVariant)
        }
    }
}

data class StaffMember(val name: String, val role: String, val avatarUrl: String)

@Composable
fun StaffItemRow(
    member: StaffMember,
    onChatClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChatClick() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.BottomEnd) {
                AsyncImage(
                    model = member.avatarUrl,
                    contentDescription = member.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                )
                // Presence Green Dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(1.5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(EspressoTertiaryFixedDim)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(text = member.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EspressoOnSurface)
                Text(text = member.role, fontSize = 11.sp, color = EspressoOnSurfaceVariant)
            }
        }

        Icon(
            imageVector = Icons.Default.Message,
            contentDescription = "Message Roster",
            tint = EspressoPrimary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun AdminCategoryTabs(
    activeFilter: String,
    onFilterSelected: (String) -> Unit
) {
    val tabs = listOf("Beverages", "Pastries", "Lunch")
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(tabs) { tab ->
            val isSelected = tab == activeFilter
            Surface(
                modifier = Modifier
                    .clickable { onFilterSelected(tab) }
                    .testTag("admin_category_tab_$tab"),
                shape = RoundedCornerShape(9999.dp),
                color = if (isSelected) EspressoPrimary else EspressoSurfaceContainer,
                contentColor = if (isSelected) EspressoOnPrimary else EspressoPrimary,
                border = if (isSelected) null else BorderStroke(1.dp, EspressoOutlineVariant)
            ) {
                Text(
                    text = tab,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun AdminMenuTableItem(
    item: MenuItemEntity,
    onEditPriceClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(EspressoSurfaceContainerLow)
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(EspressoSurfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Coffee, contentDescription = null, tint = EspressoPrimary, modifier = Modifier.size(14.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = item.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = EspressoOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(text = item.category, fontSize = 11.sp, color = EspressoOnSurfaceVariant)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = String.format("$%.2f", item.price),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = EspressoOnSurface
            )

            // Stock badge status
            val badgeBg = if (item.status.contains("low", true)) EspressoSurfaceContainerHighest else EspressoTertiaryFixed.copy(alpha = 0.5f)
            val badgeColor = if (item.status.contains("low", true)) EspressoOnSurfaceVariant else EspressoOnTertiaryFixedVariant
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(badgeBg)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(text = item.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = badgeColor)
            }

            IconButton(onClick = onEditPriceClick, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Price", tint = EspressoPrimary, modifier = Modifier.size(14.dp))
            }

            IconButton(onClick = onDeleteClick, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = EspressoError, modifier = Modifier.size(14.dp))
            }
        }
    }
}

private const val sizeHeader = 14

@Composable
fun AddNewItemDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Coffee") }
    var priceStr by remember { mutableStateOf("") }
    var tagline by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Add New Menu Item", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Coffee, Tea, Snacks, Pastries, Meals)") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price ($)") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tagline,
                    onValueChange = { tagline = it },
                    label = { Text("Short Description") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceStr.toDoubleOrNull() ?: 0.0
                    if (name.isNotEmpty() && price > 0.0) {
                        onSubmit(name, category, price, tagline)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EspressoPrimary)
            ) {
                Text("Add Item")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = EspressoError)
            }
        }
    )
}

// Fixed color matching
val EspressoOnTertiaryFixedVariant = Color(0xFF005312)
