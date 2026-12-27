package com.khedemti.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khedemti.app.ui.i18n.AppLanguage
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.i18n.stringsForLanguage
import com.khedemti.app.ui.screens.BillingScreen
import com.khedemti.app.ui.screens.CalendarScreen
import com.khedemti.app.ui.screens.CatalogScreen
import com.khedemti.app.ui.screens.CompanySettingsScreen
import com.khedemti.app.ui.screens.DashboardScreen
import com.khedemti.app.ui.screens.ReportsScreen
import com.khedemti.app.ui.theme.KhedemtiColors
import com.khedemti.app.ui.theme.KhedemtiTheme
import com.khedemti.app.ui.viewmodel.KhedemtiViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: KhedemtiViewModel by viewModels {
        KhedemtiViewModel.Factory((application as KhedemtiApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KhedemtiRoot(viewModel = viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhedemtiRoot(viewModel: KhedemtiViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { stringsForLanguage(state.language) }
    val layoutDirection = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    var currentNavIndex by remember { mutableIntStateOf(0) }
    var billingSubTab by remember { mutableIntStateOf(0) }
    var catalogSubTab by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        KhedemtiTheme {
            if (showSettings) {
                CompanySettingsScreen(
                    company = state.company,
                    currentLanguage = state.language,
                    onSelectLanguage = viewModel::setLanguage,
                    onSaveCompany = viewModel::saveCompanyProfile,
                    onLoadDemoData = viewModel::loadDemoData,
                    onClearAllData = viewModel::clearAllData,
                    onBack = { showSettings = false }
                )
            } else {
                val topTitle = when (currentNavIndex) {
                    0 -> strings.appName
                    1 -> strings.weeklyPlanner
                    2 -> strings.navBilling
                    3 -> strings.navCatalog
                    else -> strings.reportsTitle
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = topTitle,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            actions = {
                                TextButton(
                                    onClick = {
                                        val nextLang = when (state.language) {
                                            AppLanguage.FR -> AppLanguage.AR
                                            AppLanguage.AR -> AppLanguage.EN
                                            AppLanguage.EN -> AppLanguage.FR
                                        }
                                        viewModel.setLanguage(nextLang)
                                    }
                                ) {
                                    Text(
                                        text = when (state.language) {
                                            AppLanguage.FR -> "FR"
                                            AppLanguage.AR -> "ع"
                                            AppLanguage.EN -> "EN"
                                        },
                                        color = Color(0xFFFDE68A),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { showSettings = true }) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = strings.companySettings,
                                        tint = Color.White
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = KhedemtiColors.Navy)
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {
                            val items = listOf(
                                Triple(strings.navDashboard, Icons.Default.Home, 0),
                                Triple(strings.navCalendar, Icons.Default.CalendarMonth, 1),
                                Triple(strings.navBilling, Icons.Default.Description, 2),
                                Triple(strings.navCatalog, Icons.Default.Inventory2, 3),
                                Triple(strings.navReports, Icons.Default.BarChart, 4)
                            )
                            items.forEach { (label, icon, idx) ->
                                NavigationBarItem(
                                    selected = currentNavIndex == idx,
                                    onClick = { currentNavIndex = idx },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentNavIndex) {
                            0 -> DashboardScreen(
                                state = state,
                                onNavigateToCalendar = { currentNavIndex = 1 },
                                onNavigateToDevis = {
                                    billingSubTab = 0
                                    currentNavIndex = 2
                                },
                                onNavigateToInvoices = {
                                    billingSubTab = 1
                                    currentNavIndex = 2
                                },
                                onNavigateToPurchases = {
                                    catalogSubTab = 1
                                    currentNavIndex = 3
                                },
                                onNavigateToReports = { currentNavIndex = 4 }
                            )

                            1 -> CalendarScreen(
                                state = state,
                                onSaveTask = viewModel::saveTask,
                                onReplanTask = viewModel::replanTask,
                                onUpdateTaskStatus = viewModel::updateTaskStatus,
                                onDeleteTask = viewModel::deleteTask
                            )

                            2 -> BillingScreen(
                                state = state,
                                initialTab = billingSubTab,
                                onSaveDevis = viewModel::saveDevis,
                                onDeleteDevis = viewModel::deleteDevis,
                                onConvertDevisToInvoice = viewModel::convertDevisToInvoice,
                                onSaveDirectInvoice = viewModel::saveDirectInvoice,
                                onDeleteInvoice = viewModel::deleteInvoice,
                                onAddPayment = viewModel::addPayment,
                                onDeletePayment = viewModel::deletePayment
                            )

                            3 -> CatalogScreen(
                                state = state,
                                initialTab = catalogSubTab,
                                onSaveProduct = viewModel::saveProduct,
                                onDeleteProduct = viewModel::deleteProduct,
                                onSavePurchase = viewModel::savePurchase,
                                onDeletePurchase = viewModel::deletePurchase,
                                onSaveCustomer = viewModel::saveCustomer,
                                onDeleteCustomer = viewModel::deleteCustomer,
                                onSaveVendor = viewModel::saveVendor,
                                onDeleteVendor = viewModel::deleteVendor
                            )

                            4 -> ReportsScreen(state = state)
                        }
                    }
                }
            }
        }
    }
}
