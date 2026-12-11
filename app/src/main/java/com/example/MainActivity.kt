package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ExpenseViewModel = viewModel()
                val transactions by viewModel.transactions.collectAsState()
                val expenseCategories by viewModel.expenseCategories.collectAsState()
                val incomeCategories by viewModel.incomeCategories.collectAsState()
                val showInterstitial by viewModel.showInterstitialDialog.collectAsState()

                var currentTab by remember { mutableIntStateOf(0) } // 0: Dashboard, 1: Khata, 2: Add, 3: Reports, 4: Settings

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                label = { Text("Dashboard") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                icon = { Icon(Icons.Default.Book, contentDescription = "Khata") },
                                label = { Text("Khata Book") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 2,
                                onClick = { currentTab = 2 },
                                icon = { Icon(Icons.Default.AddCircle, contentDescription = "Add") },
                                label = { Text("Add (+)") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 3,
                                onClick = { currentTab = 3 },
                                icon = { Icon(Icons.Default.BarChart, contentDescription = "Reports") },
                                label = { Text("Reports") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 4,
                                onClick = { currentTab = 4 },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                label = { Text("Settings") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentTab) {
                            0 -> DashboardScreen(
                                transactions = transactions,
                                onAddClick = { currentTab = 2 },
                                onDeleteTransaction = { id -> viewModel.deleteTransaction(id) }
                            )
                            1 -> KhataScreen(
                                transactions = transactions,
                                onToggleSettled = { id, settled -> viewModel.updateSettledStatus(id, settled) }
                            )
                            2 -> AddTransactionScreen(
                                expenseCategories = expenseCategories,
                                incomeCategories = incomeCategories,
                                onAddCategory = { type, name -> viewModel.addCategory(type, name) },
                                onSaveTransaction = { type, category, personName, amount, date, dueDate, paymentMode, note ->
                                    viewModel.addTransaction(type, category, personName, amount, date, dueDate, paymentMode, note)
                                    currentTab = 0
                                },
                                onBack = { currentTab = 0 }
                            )
                            3 -> ReportsScreen(
                                transactions = transactions,
                                onExportCsv = { viewModel.exportCsvData() }
                            )
                            4 -> SettingsScreen(
                                onExportJson = { viewModel.exportJsonData() },
                                onImportJson = { json, cb -> viewModel.importJsonData(json, cb) },
                                onExportCsv = { viewModel.exportCsvData() }
                            )
                        }
                    }

                    if (showInterstitial) {
                        AdMobInterstitialSimulationDialog(
                            onDismiss = { viewModel.dismissInterstitial() }
                        )
                    }
                }
            }
        }
    }
}
