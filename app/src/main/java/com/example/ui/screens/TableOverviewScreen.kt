package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.database.TableEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.CafeViewModel

@Composable
fun TableOverviewScreen(
    viewModel: CafeViewModel,
    onNavigateToMenu: () -> Unit,
    showSnackbar: (String) -> Unit
) {
    val tables by viewModel.filteredTables.collectAsState()
    val activeFilter by viewModel.tableFilter.collectAsState()
    val selectedTableId by viewModel.selectedTableId.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TableOverviewAppBar()
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.addNewTableMock()
                    showSnackbar("Successfully added a new table to Floor 1!")
                },
                containerColor = EspressoPrimary,
                contentColor = EspressoOnPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .testTag("add_table_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add New Table")
            }
        },
        containerColor = EspressoBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Table Overview",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoPrimary
                    )
                    Text(
                        text = "${tables.size} Tables • Floor 1",
                        fontSize = 14.sp,
                        color = EspressoOnSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        viewModel.combineTablesMock { msg ->
                            showSnackbar(msg)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EspressoPrimaryContainer,
                        contentColor = EspressoOnPrimaryContainer
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("combine_tables_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.MergeType,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Combine Tables",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Status Filter Chips Row
            StatusFilterChips(
                activeFilter = activeFilter,
                onFilterSelected = { viewModel.setTableFilter(it) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tables Grid
            if (tables.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EspressoPrimary)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 12.dp)
                ) {
                    items(tables, key = { it.id }) { table ->
                        TableCard(
                            table = table,
                            isSelected = selectedTableId == table.id,
                            onClick = {
                                viewModel.selectTable(table.id)
                                onNavigateToMenu()
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableOverviewAppBar() {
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 8.dp)) {
                    Text(text = "Staff Profile", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = EspressoPrimary)
                    Text(text = "Morning Shift", fontSize = 9.sp, color = EspressoOnSurfaceVariant)
                }
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuBJbrezYp_Qwh2RHwIly7b4wRqJ9vzpaDCj5v8SpFcGVFdZaXkZtQAKoApyA6U1vqVD8_xnFoJFS8ZyUS9hV2YqJCdYCfChd09HJp4NKck4v4Wa9R9juTTq4BNsM7bLpiOZc_XA-iY0Ji14LbWpZND8fPCLvEmJOawyyhBmrdGl4XCzLAmICFhmbUhQmSuw4y9hGBAnqo47BTEHsEyvGK-INCmV7gWpfwnVFYCc_ncer5rLPwJ2syXAOjOrJ14cMCPfOs9ngQ29qs0",
                    contentDescription = "Staff Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(EspressoSurfaceContainerHigh)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = EspressoSurfaceContainerLow
        )
    )
}

@Composable
fun StatusFilterChips(
    activeFilter: String,
    onFilterSelected: (String) -> Unit
) {
    val filters = listOf("All Tables", "Available", "Occupied", "Reserved")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { filter ->
            val isSelected = (filter == "All Tables" && activeFilter == "All") || (filter == activeFilter)
            val mappedFilter = if (filter == "All Tables") "All" else filter

            Surface(
                modifier = Modifier
                    .clickable { onFilterSelected(mappedFilter) }
                    .testTag("filter_chip_$mappedFilter"),
                shape = RoundedCornerShape(9999.dp),
                color = if (isSelected) EspressoPrimary else EspressoSurfaceContainerHigh,
                contentColor = if (isSelected) EspressoOnPrimary else EspressoOnSurfaceVariant,
                border = if (isSelected) null else BorderStroke(1.dp, EspressoOutlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (filter != "All Tables") {
                        val dotColor = when (filter) {
                            "Available" -> EspressoSurfaceDim
                            "Occupied" -> EspressoPrimaryContainer
                            "Reserved" -> EspressoTertiaryFixedDim
                            else -> EspressoSurfaceDim
                        }
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = filter,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun TableCard(
    table: TableEntity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val status = table.status.lowercase()
    val isOccupied = status == "occupied"
    val isReserved = status == "reserved"

    val containerColor = when {
        isOccupied -> EspressoPrimaryContainer
        isReserved -> EspressoTertiaryFixedDim
        else -> EspressoSurface
    }

    val contentColor = when {
        isOccupied -> EspressoOnPrimary
        isReserved -> EspressoTertiary
        else -> EspressoOnSurface
    }

    val dotColor = when {
        isOccupied -> EspressoOnPrimaryContainer
        isReserved -> EspressoTertiaryFixed
        else -> EspressoSurfaceDim
    }

    val borderStroke = if (status == "available") BorderStroke(1.dp, EspressoOutlineVariant) else null

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = borderStroke,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth()
            .testTag("table_card_${table.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = String.format("%02d", table.id),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOccupied) EspressoOnPrimary else EspressoPrimary
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }

            // Card Footer
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = if (isOccupied) EspressoOnPrimaryContainer else EspressoOnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${table.capacity} Capacity",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isOccupied) EspressoOnPrimaryContainer else EspressoOnSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = table.status.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = if (isOccupied) EspressoOnPrimaryContainer else EspressoOnSurfaceVariant
                    )
                    Text(
                        text = table.timeOrElapsed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOccupied) EspressoOnPrimary else EspressoPrimary
                    )
                }
            }
        }
    }
}
