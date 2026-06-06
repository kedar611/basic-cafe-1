package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.MenuDetailScreen
import com.example.ui.screens.OrderTrackerScreen
import com.example.ui.screens.TableOverviewScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CafeViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: CafeViewModel = viewModel()
                var currentTabIndex by remember { mutableIntStateOf(0) }
                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier.testTag("bottom_nav_bar")
                        ) {
                            NavigationBarItem(
                                selected = currentTabIndex == 0,
                                onClick = { currentTabIndex = 0 },
                                label = { Text("Tables") },
                                icon = { Icon(Icons.Default.GridView, contentDescription = "Tables") },
                                modifier = Modifier.testTag("nav_tab_tables")
                            )

                            NavigationBarItem(
                                selected = currentTabIndex == 1,
                                onClick = { currentTabIndex = 1 },
                                label = { Text("Menu") },
                                icon = { Icon(Icons.Default.Book, contentDescription = "Menu") },
                                modifier = Modifier.testTag("nav_tab_menu")
                            )

                            NavigationBarItem(
                                selected = currentTabIndex == 2,
                                onClick = { currentTabIndex = 2 },
                                label = { Text("Orders") },
                                icon = { Icon(Icons.Default.Receipt, contentDescription = "Orders") },
                                modifier = Modifier.testTag("nav_tab_orders")
                            )

                            NavigationBarItem(
                                selected = currentTabIndex == 3,
                                onClick = { currentTabIndex = 3 },
                                label = { Text("Bills") },
                                icon = { Icon(Icons.Default.Payments, contentDescription = "Bills") },
                                modifier = Modifier.testTag("nav_tab_bills")
                            )

                            NavigationBarItem(
                                selected = currentTabIndex == 4,
                                onClick = { currentTabIndex = 4 },
                                label = { Text("Admin") },
                                icon = { Icon(Icons.Default.Analytics, contentDescription = "Admin") },
                                modifier = Modifier.testTag("nav_tab_admin")
                            )
                        }
                    },
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    // Beautiful transition crossfade between the screens
                    Crossfade(
                        targetState = currentTabIndex,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        label = "screen_crossfade"
                    ) { tabIndex ->
                        when (tabIndex) {
                            0 -> TableOverviewScreen(
                                viewModel = viewModel,
                                onNavigateToMenu = { currentTabIndex = 1 },
                                showSnackbar = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                            1 -> MenuDetailScreen(
                                viewModel = viewModel,
                                showSnackbar = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                            2 -> OrderTrackerScreen(
                                viewModel = viewModel,
                                showSnackbar = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                            3 -> CheckoutScreen(
                                viewModel = viewModel,
                                showSnackbar = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                            4 -> AdminDashboardScreen(
                                viewModel = viewModel,
                                showSnackbar = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
