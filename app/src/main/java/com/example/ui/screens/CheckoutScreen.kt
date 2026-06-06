package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.database.MenuItemEntity
import com.example.data.database.OrderItemEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.CafeViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: CafeViewModel,
    showSnackbar: (String) -> Unit
) {
    val selectedTableId by viewModel.selectedTableId.collectAsState()
    val tableList by viewModel.tables.collectAsState()
    val activeOrder by viewModel.activeOrderItems.collectAsState()
    val checkoutNoteText by viewModel.checkoutNote.collectAsState()
    val isProcessing by viewModel.isCheckoutProcessing.collectAsState()
    val successMsg by viewModel.checkoutSuccessMsg.collectAsState()

    var selectedPaymentMethod by remember { mutableStateOf("Card") } // "Card" or "Cash"

    val activeTable = tableList.find { it.id == selectedTableId }
    val tableNumStr = String.format("%02d", selectedTableId)

    // Invoice Calculations
    val subtotal = activeOrder.sumOf { it.price * it.quantity }
    val gst = subtotal * 0.18
    // Apply loyalty discount 10% if table has items
    val loyaltyDiscount = if (subtotal > 0) subtotal * 0.10 else 0.0
    val grandTotal = subtotal + gst - loyaltyDiscount

    LaunchedEffect(successMsg) {
        successMsg?.let {
            showSnackbar(it)
            viewModel.resetCheckoutSuccess()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CheckoutAppBar()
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
            // Breadcrumbs and checkout target section
            item {
                Column {
                    Row(
                        modifier = Modifier.padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Billing", fontSize = 11.sp, color = EspressoOnSurfaceVariant)
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            modifier = Modifier.size(11.dp),
                            tint = EspressoOnSurfaceVariant
                        )
                        Text(
                            text = "Checkout",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EspressoPrimary
                        )
                    }

                    Text(
                        text = "Checkout: Table $tableNumStr",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoPrimary
                    )

                    Text(
                        text = "Server: Alex Johnson • ${activeTable?.guestCount ?: 4} Guests • Time Elapsed: 48m",
                        fontSize = 13.sp,
                        color = EspressoOnSurfaceVariant
                    )
                }
            }

            // Export Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSnackbar("Invoice exported as PDF successfully.") },
                        border = BorderStroke(1.dp, EspressoPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EspressoPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("export_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Export as PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showSnackbar("Print job sent to billing printer.") },
                        border = BorderStroke(1.dp, EspressoPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EspressoPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("print_bill_button")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Print Bill", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Order Summary List Card
            item {
                Card(
                    border = BorderStroke(1.dp, EspressoPrimary.copy(alpha = 0.08f)),
                    colors = CardDefaults.cardColors(containerColor = EspressoSurfaceContainerLowest),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Card Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EspressoSurfaceContainerLow)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "Order Summary",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = EspressoPrimary
                            )
                        }

                        // Summary Rows
                        if (activeOrder.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "This table has no active orders currently.",
                                    color = EspressoOnSurfaceVariant,
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                activeOrder.forEachIndexed { index, orderItem ->
                                    CheckoutItemRow(
                                        orderItem = orderItem,
                                        onIncrement = {
                                            viewModel.addItemToOrder(
                                                MenuItemEntity(
                                                    name = orderItem.menuItemName,
                                                    category = "Coffee",
                                                    price = orderItem.price,
                                                    originalImageUrl = "",
                                                    tagline = orderItem.notes
                                                )
                                            )
                                        },
                                        onDecrement = {
                                            viewModel.removeItemFromOrder(orderItem)
                                        }
                                    )
                                    if (index < activeOrder.lastIndex) {
                                        HorizontalDivider(
                                            color = EspressoOutlineVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Staff Internal Notes Field
            item {
                Card(
                    border = BorderStroke(1.dp, EspressoPrimary.copy(alpha = 0.08f)),
                    colors = CardDefaults.cardColors(containerColor = EspressoSurfaceContainerLowest),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "INTERNAL NOTES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = EspressoPrimary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = checkoutNoteText,
                            onValueChange = { viewModel.updateCheckoutNote(it) },
                            placeholder = { Text(text = "Add a note about this checkout...", fontSize = 13.sp) },
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EspressoPrimary,
                                unfocusedBorderColor = EspressoOutlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .testTag("checkout_notes_field")
                        )
                    }
                }
            }

            // Bill Breakdown and Grand Operations Card
            item {
                Card(
                    border = BorderStroke(1.dp, EspressoPrimary.copy(alpha = 0.08f)),
                    colors = CardDefaults.cardColors(containerColor = EspressoSurfaceContainerLowest),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Bill Breakdown", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
                        Spacer(modifier = Modifier.height(14.dp))

                        // Rows
                        BreakdownCostRow(label = "Subtotal", amount = subtotal)
                        BreakdownCostRow(label = "GST (18%)", amount = gst)
                        BreakdownCostRow(label = "Loyalty Discount (10%)", amount = -loyaltyDiscount, textColor = EspressoOnTertiaryContainer)

                        HorizontalDivider(
                            color = EspressoOutlineVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Grand Total", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
                            Text(
                                text = String.format("$%.2f", grandTotal),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = EspressoPrimary,
                                modifier = Modifier.testTag("grand_total_text")
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Payment Methods Selector Group
                        Text(
                            text = "PAYMENT METHOD",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            color = EspressoPrimary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PaymentMethodSegment(
                                label = "Card",
                                icon = { Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                isSelected = selectedPaymentMethod == "Card",
                                onClick = { selectedPaymentMethod = "Card" },
                                modifier = Modifier.weight(1f)
                            )

                            PaymentMethodSegment(
                                label = "Cash",
                                icon = { Icon(Icons.Default.LocalAtm, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                isSelected = selectedPaymentMethod == "Cash",
                                onClick = { selectedPaymentMethod = "Cash" },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Complete Checkout Button with loading spinner
                        Button(
                            onClick = { viewModel.completeCheckout(selectedTableId) },
                            enabled = activeOrder.isNotEmpty() && !isProcessing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF274E13), // Exact custom Forest Green color from POS
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("complete_checkout_button")
                        ) {
                            if (isProcessing) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Processing Checkout...", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Complete Checkout", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Table will be marked as 'Available' immediately after completion.",
                            fontSize = 12.sp,
                            color = EspressoOnSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Customer Loyalty delight card (Bento banner section)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EspressoPrimaryContainer)
                ) {
                    // Delightful Espresso Machine background loaded beautifully
                    AsyncImage(
                        model = "https://lh3.googleusercontent.com/aida-public/AB6AXuAwj0jWKlYH0zdwf5DrZhLj7nsDfRxedtkUpXQvuE7RPob7PQ4b4P-ts44sPW5HdutRek6qLcmKKr4wRWKnnvvBg4y3XQIIYNsKy2KUIR3mjQySjsXEJ-IIqe4KQGAiiYNBWvqCkqGEglGcrgybisy4d0cff-Zi8RLuUh-H-_AUz8KKRDcdeTUYvp9OoxKla5RBCf9O6FXuK4qeDPtk5Y2bq8w5L387ysjFVhBH4EGRx4i_5v2nN5PthM3noP-TmPR3Hik8yEH2o3I",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.45f,
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "Customer Loyalty",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Member: Jonathan Doe • 480 Points Available",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutAppBar() {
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
            AsyncImage(
                model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDFrDpcr6IZhxYMaogxR0m1_F6g8ZkVzEOUPobRNeduwJCU9my1un6Lu5CY5dnZEEOHQn6gALjIhHBmt-imOdnIzABzP5AWhrZcX5djKw8KaTRZXonEi1FVWJr2Mi63l_2MIB7oPhFyx6ZjYIoXk0dj4Kx1LtsYTSMIOewqiSBpF1sjLf7kTsEUJEy4SGPS_-Z19VdWJoSB4FH6HM1v65mx0A0BYM154QMRTuvYle32PGerhBK5cR4Fhc7kmlQVryxbE3XNByRdJ4Q",
                contentDescription = "Staff Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(EspressoSurfaceContainerHigh)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = EspressoSurface)
    )
}

@Composable
fun CheckoutItemRow(
    orderItem: OrderItemEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = Modifier.weight(1.0f),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(EspressoSurfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (orderItem.menuItemName.contains("toast", true) || orderItem.menuItemName.contains("eggs", true)) Icons.Default.Restaurant else Icons.Default.Coffee,
                    contentDescription = null,
                    tint = EspressoPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(text = orderItem.menuItemName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EspressoPrimary)
                if (orderItem.notes.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        orderItem.notes.split(",").forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(EspressoSurfaceContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(text = tag.trim(), fontSize = 10.sp, color = EspressoOnSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.widthIn(min = 100.dp)
        ) {
            Text(
                text = "${orderItem.quantity} x " + String.format("$%.2f", orderItem.price),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = EspressoPrimary
            )
            Text(
                text = String.format("$%.2f", orderItem.price * orderItem.quantity),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = EspressoPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )

            // Quantity adjusters in real checkout (extremely interactive!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = EspressoError, modifier = Modifier.size(14.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = EspressoOnTertiaryContainer, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
fun BreakdownCostRow(
    label: String,
    amount: Double,
    textColor: Color = EspressoOnSurfaceVariant
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 14.sp, color = textColor)
        Text(
            text = String.format(if (amount >= 0) "$%.2f" else "-$%.2f", Math.abs(amount)),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun PaymentMethodSegment(
    label: String,
    icon: @Composable () -> Unit,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            2.dp,
            if (isSelected) EspressoPrimary else EspressoOutlineVariant
        ),
        color = if (isSelected) EspressoPrimary else Color.Transparent,
        contentColor = if (isSelected) Color.White else EspressoOnSurfaceVariant,
        modifier = modifier
            .height(48.dp)
            .testTag("payment_method_$label")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
