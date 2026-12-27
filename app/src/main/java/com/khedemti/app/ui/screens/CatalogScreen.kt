package com.khedemti.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.khedemti.app.data.entity.CategoryEntity
import com.khedemti.app.data.entity.CategoryType
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.InvoiceWithDetails
import com.khedemti.app.data.entity.ProductEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.VendorEntity
import com.khedemti.app.domain.CostCalculator
import com.khedemti.app.ui.components.ConfirmDeleteDialog
import com.khedemti.app.ui.components.EmptyStateBox
import com.khedemti.app.ui.components.SearchField
import com.khedemti.app.ui.components.SimpleDropdownSelector
import com.khedemti.app.ui.components.StatusPill
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors
import com.khedemti.app.ui.viewmodel.KhedemtiUiState
import com.khedemti.app.util.Formatters

@Composable
fun CatalogScreen(
    state: KhedemtiUiState,
    initialTab: Int = 0,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onSavePurchase: (ProductPurchaseEntity, Boolean) -> Unit,
    onDeletePurchase: (ProductPurchaseEntity) -> Unit,
    onSaveCustomer: (CustomerEntity) -> Unit,
    onDeleteCustomer: (CustomerEntity) -> Unit,
    onSaveVendor: (VendorEntity) -> Unit,
    onDeleteVendor: (VendorEntity) -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit = {},
    onDeleteCategory: (CategoryEntity) -> Unit = {}
) {
    val s = LocalAppStrings.current
    val currency = state.company.currencySymbol
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var searchQuery by remember { mutableStateOf("") }

    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }

    var editingPurchase by remember { mutableStateOf<ProductPurchaseEntity?>(null) }
    var showPurchaseDialog by remember { mutableStateOf(false) }

    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var showCustomerDialog by remember { mutableStateOf(false) }

    var editingVendor by remember { mutableStateOf<VendorEntity?>(null) }
    var showVendorDialog by remember { mutableStateOf(false) }

    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    var pendingDeleteLabel by remember { mutableStateOf<String?>(null) }
    var pendingDeleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val vendorMap = remember(state.vendors) { state.vendors.associateBy { it.id } }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = KhedemtiColors.Navy,
                edgePadding = 12.dp
            ) {
                listOf(s.tabProducts, s.tabPurchases, s.tabCustomers, s.tabVendors, s.tabCategories).forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = {
                            selectedTab = idx
                            searchQuery = ""
                        },
                        text = { Text(title, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium) }
                    )
                }
            }

            SearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            when (selectedTab) {
                0 -> {
                    val filtered = remember(state.products, searchQuery) {
                        state.products.filter {
                            searchQuery.isBlank() ||
                                it.name.contains(searchQuery, ignoreCase = true) ||
                                it.category.contains(searchQuery, ignoreCase = true) ||
                                it.sku.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateBox(Icons.Default.Inventory2, s.noDataYet)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { prod ->
                                val marginPct = CostCalculator.marginPercent(prod.purchasePrice, prod.sellingPrice)
                                val unitProfit = CostCalculator.unitMargin(prod.purchasePrice, prod.sellingPrice)
                                val vendorName = prod.vendorId?.let { vendorMap[it]?.name }
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                val (ptBg, ptFg) = com.khedemti.app.ui.components.productTypeColors(prod.productType)
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        prod.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    StatusPill(
                                                        text = com.khedemti.app.ui.components.productTypeShortLabel(prod.productType, s),
                                                        containerColor = ptBg,
                                                        contentColor = ptFg
                                                    )
                                                }
                                                Text(
                                                    listOf(prod.category, prod.sku, vendorName)
                                                        .filterNotNull()
                                                        .filter { it.isNotBlank() }
                                                        .joinToString(" • "),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = KhedemtiColors.TextSecondary
                                                )
                                            }
                                            Row {
                                                IconButton(onClick = {
                                                    editingProduct = prod
                                                    showProductDialog = true
                                                }) {
                                                    Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                                }
                                                IconButton(onClick = {
                                                    pendingDeleteLabel = prod.name
                                                    pendingDeleteAction = { onDeleteProduct(prod) }
                                                }) {
                                                    Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    "${s.cost}: ${Formatters.money(prod.purchasePrice, currency)} / ${prod.unit}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = KhedemtiColors.TextSecondary
                                                )
                                                Text(
                                                    "${s.price}: ${Formatters.money(prod.sellingPrice, currency)} / ${prod.unit}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = KhedemtiColors.Navy
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                StatusPill(
                                                    text = "+${Formatters.money(unitProfit, currency)} (${Formatters.percent(marginPct)})",
                                                    containerColor = KhedemtiColors.EmeraldContainer,
                                                    contentColor = KhedemtiColors.Emerald
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    "${s.stockQuantity}: ${Formatters.number(prod.stockQuantity)} ${prod.unit}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = KhedemtiColors.TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val filtered = remember(state.purchases, searchQuery) {
                        state.purchases.filter {
                            searchQuery.isBlank() ||
                                it.itemName.contains(searchQuery, ignoreCase = true) ||
                                it.jobRef.contains(searchQuery, ignoreCase = true) ||
                                it.category.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    val totalSpent = remember(filtered) { filtered.sumOf { it.totalCost } }
                    Column(modifier = Modifier.fillMaxSize()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = KhedemtiColors.AmberContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.totalCosts, style = MaterialTheme.typography.titleSmall, color = Color(0xFF78350F))
                                Text(
                                    Formatters.money(totalSpent, currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = KhedemtiColors.Amber
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (filtered.isEmpty()) {
                            EmptyStateBox(Icons.Default.ShoppingCart, s.noDataYet)
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filtered, key = { it.id }) { purchase ->
                                    val vendorName = purchase.vendorId?.let { vendorMap[it]?.name }
                                    val amort = if (purchase.isAmortizable) {
                                        CostCalculator.calculatePurchaseAmortization(purchase)
                                    } else null
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(purchase.itemName, style = MaterialTheme.typography.titleSmall)
                                                    Text(
                                                        listOf(
                                                            Formatters.dateMillis(purchase.purchaseDate),
                                                            vendorName,
                                                            purchase.jobRef
                                                        ).filterNotNull().filter { it.isNotBlank() }.joinToString(" • "),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = KhedemtiColors.TextSecondary
                                                    )
                                                    Text(
                                                        "${Formatters.number(purchase.quantity)} ${purchase.unit} × ${Formatters.money(purchase.unitCost, currency)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = KhedemtiColors.TextSecondary
                                                    )
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        Formatters.money(purchase.totalCost, currency),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = KhedemtiColors.Crimson
                                                    )
                                                    Row {
                                                        IconButton(onClick = {
                                                            editingPurchase = purchase
                                                            showPurchaseDialog = true
                                                        }) {
                                                            Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                                        }
                                                        IconButton(onClick = {
                                                            pendingDeleteLabel = purchase.itemName
                                                            pendingDeleteAction = { onDeletePurchase(purchase) }
                                                        }) {
                                                            Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                                        }
                                                    }
                                                }
                                            }
                                            if (amort != null) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    StatusPill(
                                                        text = "${s.monthlyAmortization}: ${Formatters.money(amort.monthlyAmortization, currency)}",
                                                        containerColor = KhedemtiColors.IndigoContainer,
                                                        contentColor = KhedemtiColors.Indigo
                                                    )
                                                    Text(
                                                        "${s.netBookValue}: ${Formatters.money(amort.netBookValue, currency)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = KhedemtiColors.Navy,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                LinearProgressIndicator(
                                                    progress = { amort.progressFraction },
                                                    color = KhedemtiColors.Indigo,
                                                    trackColor = KhedemtiColors.BorderLight,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val filtered = remember(state.customers, searchQuery) {
                        state.customers.filter {
                            searchQuery.isBlank() ||
                                it.name.contains(searchQuery, ignoreCase = true) ||
                                it.phone.contains(searchQuery, ignoreCase = true) ||
                                it.city.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateBox(Icons.Default.People, s.noDataYet)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { cust ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cust.name, style = MaterialTheme.typography.titleSmall)
                                            if (cust.phone.isNotBlank()) {
                                                Text(cust.phone, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.Navy)
                                            }
                                            val loc = listOf(cust.address, cust.city).filter { it.isNotBlank() }.joinToString(", ")
                                            if (loc.isNotBlank()) {
                                                Text(loc, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
                                            }
                                            if (cust.notes.isNotBlank()) {
                                                Text(cust.notes, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                            }
                                        }
                                        IconButton(onClick = {
                                            editingCustomer = cust
                                            showCustomerDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                        }
                                        IconButton(onClick = {
                                            pendingDeleteLabel = cust.name
                                            pendingDeleteAction = { onDeleteCustomer(cust) }
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    val filtered = remember(state.vendors, searchQuery) {
                        state.vendors.filter {
                            searchQuery.isBlank() ||
                                it.name.contains(searchQuery, ignoreCase = true) ||
                                it.companyName.contains(searchQuery, ignoreCase = true) ||
                                it.category.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateBox(Icons.Default.Store, s.noDataYet)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { vendor ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(vendor.name, style = MaterialTheme.typography.titleSmall)
                                                if (vendor.category.isNotBlank()) {
                                                    StatusPill(
                                                        text = vendor.category,
                                                        containerColor = KhedemtiColors.NavyContainer,
                                                        contentColor = KhedemtiColors.Navy
                                                    )
                                                }
                                            }
                                            if (vendor.companyName.isNotBlank()) {
                                                Text(vendor.companyName, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
                                            }
                                            if (vendor.phone.isNotBlank()) {
                                                Text(vendor.phone, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.Navy)
                                            }
                                            if (vendor.address.isNotBlank()) {
                                                Text(vendor.address, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                            }
                                        }
                                        IconButton(onClick = {
                                            editingVendor = vendor
                                            showVendorDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                        }
                                        IconButton(onClick = {
                                            pendingDeleteLabel = vendor.name
                                            pendingDeleteAction = { onDeleteVendor(vendor) }
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    val filtered = remember(state.categories, searchQuery) {
                        state.categories.filter {
                            searchQuery.isBlank() ||
                                it.name.contains(searchQuery, ignoreCase = true) ||
                                it.description.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateBox(Icons.Default.Category, s.noDataYet)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { cat ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cat.name, style = MaterialTheme.typography.titleSmall)
                                            if (cat.description.isNotBlank()) {
                                                Text(cat.description, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
                                            }
                                        }
                                        IconButton(onClick = {
                                            editingCategory = cat
                                            showCategoryDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                        }
                                        IconButton(onClick = {
                                            pendingDeleteLabel = cat.name
                                            pendingDeleteAction = { onDeleteCategory(cat) }
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                when (selectedTab) {
                    0 -> {
                        editingProduct = null
                        showProductDialog = true
                    }
                    1 -> {
                        editingPurchase = null
                        showPurchaseDialog = true
                    }
                    2 -> {
                        editingCustomer = null
                        showCustomerDialog = true
                    }
                    3 -> {
                        editingVendor = null
                        showVendorDialog = true
                    }
                    4 -> {
                        editingCategory = null
                        showCategoryDialog = true
                    }
                }
            },
            containerColor = KhedemtiColors.Amber,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = s.add)
        }
    }

    if (showProductDialog) {
        ProductEditorDialog(
            initial = editingProduct,
            categories = state.categories,
            vendors = state.vendors,
            currency = currency,
            onSave = {
                onSaveProduct(it)
                showProductDialog = false
            },
            onDismiss = { showProductDialog = false }
        )
    }

    if (showPurchaseDialog) {
        PurchaseEditorDialog(
            initial = editingPurchase,
            products = state.products,
            vendors = state.vendors,
            invoices = state.invoices,
            currency = currency,
            onSave = { purchase, updateStock ->
                onSavePurchase(purchase, updateStock)
                showPurchaseDialog = false
            },
            onDismiss = { showPurchaseDialog = false }
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            initial = editingCategory,
            onSave = {
                onSaveCategory(it)
                showCategoryDialog = false
            },
            onDismiss = { showCategoryDialog = false }
        )
    }

    if (showCustomerDialog) {
        CustomerEditorDialog(
            initial = editingCustomer,
            onSave = {
                onSaveCustomer(it)
                showCustomerDialog = false
            },
            onDismiss = { showCustomerDialog = false }
        )
    }

    if (showVendorDialog) {
        VendorEditorDialog(
            initial = editingVendor,
            onSave = {
                onSaveVendor(it)
                showVendorDialog = false
            },
            onDismiss = { showVendorDialog = false }
        )
    }

    if (pendingDeleteLabel != null && pendingDeleteAction != null) {
        ConfirmDeleteDialog(
            itemName = pendingDeleteLabel!!,
            onConfirm = {
                pendingDeleteAction?.invoke()
                pendingDeleteLabel = null
                pendingDeleteAction = null
            },
            onDismiss = {
                pendingDeleteLabel = null
                pendingDeleteAction = null
            }
        )
    }
}

@Composable
private fun ProductEditorDialog(
    initial: ProductEntity?,
    categories: List<CategoryEntity>,
    vendors: List<VendorEntity>,
    currency: String,
    onSave: (ProductEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var sku by remember { mutableStateOf(initial?.sku ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            categories.firstOrNull { it.id == initial?.categoryId }
                ?: categories.firstOrNull { it.name.equals(initial?.category, ignoreCase = true) }
        )
    }
    var category by remember { mutableStateOf(initial?.category ?: selectedCategory?.name ?: "Plomberie") }
    var productType by remember { mutableStateOf(initial?.productType ?: com.khedemti.app.data.entity.ProductType.UNIT) }
    var unit by remember { mutableStateOf(initial?.unit ?: "pcs") }
    var purchasePrice by remember { mutableStateOf(initial?.purchasePrice?.toString() ?: "") }
    var sellingPrice by remember { mutableStateOf(initial?.sellingPrice?.toString() ?: "") }
    var stockQty by remember { mutableStateOf(initial?.stockQuantity?.toString() ?: "0") }
    var selectedVendor by remember { mutableStateOf(vendors.firstOrNull { it.id == initial?.vendorId }) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    val pCost = purchasePrice.toDoubleOrNull() ?: 0.0
    val pSell = sellingPrice.toDoubleOrNull() ?: 0.0
    val unitProfit = CostCalculator.unitMargin(pCost, pSell)
    val marginPct = CostCalculator.marginPercent(pCost, pSell)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) s.addProduct else s.editProduct) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.productName) }, modifier = Modifier.fillMaxWidth())
                SimpleDropdownSelector(
                    label = s.productType,
                    options = com.khedemti.app.data.entity.ProductType.all,
                    selectedOption = productType,
                    optionLabel = { com.khedemti.app.ui.components.productTypeLabel(it, s) },
                    onSelect = { newType ->
                        productType = newType
                        unit = com.khedemti.app.data.entity.ProductType.defaultUnit(newType)
                    }
                )
                if (categories.isNotEmpty()) {
                    SimpleDropdownSelector(
                        label = s.tabCategories,
                        options = categories,
                        selectedOption = selectedCategory,
                        optionLabel = { it.name },
                        onSelect = { cat ->
                            selectedCategory = cat
                            category = cat.name
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text(s.category) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text(s.unit) }, modifier = Modifier.weight(0.7f))
                }
                OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text(s.sku) }, modifier = Modifier.fillMaxWidth())
                if (vendors.isNotEmpty()) {
                    SimpleDropdownSelector(
                        label = s.vendor,
                        options = vendors,
                        selectedOption = selectedVendor,
                        optionLabel = { it.name },
                        onSelect = { selectedVendor = it }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = purchasePrice,
                        onValueChange = { purchasePrice = it },
                        label = { Text(s.purchasePrice) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sellingPrice,
                        onValueChange = { sellingPrice = it },
                        label = { Text(s.sellingPrice) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = KhedemtiColors.EmeraldContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(s.margin, style = MaterialTheme.typography.labelMedium, color = KhedemtiColors.Emerald)
                        Text(
                            "${Formatters.money(unitProfit, currency)} (${Formatters.percent(marginPct)})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = KhedemtiColors.Emerald
                        )
                    }
                }
                OutlinedTextField(
                    value = stockQty,
                    onValueChange = { stockQty = it },
                    label = { Text(s.stockQuantity) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(s.notes) }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            ProductEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                sku = sku.trim(),
                                categoryId = selectedCategory?.id,
                                category = category.trim().ifBlank { "Matériaux" },
                                productType = productType,
                                unit = unit.trim().ifBlank { com.khedemti.app.data.entity.ProductType.defaultUnit(productType) },
                                vendorId = selectedVendor?.id,
                                purchasePrice = pCost,
                                sellingPrice = pSell,
                                stockQuantity = stockQty.toDoubleOrNull() ?: 0.0,
                                notes = notes.trim()
                            )
                        )
                    }
                }
            ) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun PurchaseEditorDialog(
    initial: ProductPurchaseEntity?,
    products: List<ProductEntity>,
    vendors: List<VendorEntity>,
    invoices: List<InvoiceWithDetails>,
    currency: String,
    onSave: (ProductPurchaseEntity, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var selectedProduct by remember { mutableStateOf(products.firstOrNull { it.id == initial?.productId }) }
    var selectedVendor by remember { mutableStateOf(vendors.firstOrNull { it.id == initial?.vendorId }) }
    var selectedInvoice by remember { mutableStateOf(invoices.firstOrNull { it.invoice.id == initial?.invoiceId }) }
    var itemName by remember { mutableStateOf(initial?.itemName ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Matériaux") }
    var unit by remember { mutableStateOf(initial?.unit ?: "pcs") }
    var quantity by remember { mutableStateOf(initial?.quantity?.toString() ?: "1") }
    var unitCost by remember { mutableStateOf(initial?.unitCost?.toString() ?: "") }
    var jobRef by remember { mutableStateOf(initial?.jobRef ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var updateStock by remember { mutableStateOf(initial == null) }
    var isAmortizable by remember { mutableStateOf(initial?.isAmortizable ?: false) }
    var usefulLifeMonths by remember { mutableStateOf((initial?.usefulLifeMonths ?: 12).toString()) }
    var salvageValue by remember { mutableStateOf((initial?.salvageValue ?: 0.0).toString()) }

    val qtyVal = quantity.toDoubleOrNull() ?: 0.0
    val costVal = unitCost.toDoubleOrNull() ?: 0.0
    val total = CostCalculator.roundCurrency(qtyVal * costVal)
    val lifeVal = (usefulLifeMonths.toIntOrNull() ?: 12).coerceAtLeast(1)
    val salvageVal = (salvageValue.toDoubleOrNull() ?: 0.0).coerceIn(0.0, total)
    val monthlyPreview = CostCalculator.roundCurrency((total - salvageVal).coerceAtLeast(0.0) / lifeVal.toDouble())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) s.addPurchase else s.edit) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (products.isNotEmpty()) {
                    SimpleDropdownSelector(
                        label = s.tabProducts,
                        options = products,
                        selectedOption = selectedProduct,
                        optionLabel = { "${it.name} (${Formatters.money(it.purchasePrice, currency)})" },
                        onSelect = { prod ->
                            selectedProduct = prod
                            itemName = prod.name
                            category = prod.category
                            unit = prod.unit
                            unitCost = prod.purchasePrice.toString()
                            selectedVendor = vendors.firstOrNull { it.id == prod.vendorId } ?: selectedVendor
                        }
                    )
                }
                OutlinedTextField(value = itemName, onValueChange = { itemName = it }, label = { Text(s.productName) }, modifier = Modifier.fillMaxWidth())
                if (vendors.isNotEmpty()) {
                    SimpleDropdownSelector(
                        label = s.vendor,
                        options = vendors,
                        selectedOption = selectedVendor,
                        optionLabel = { it.name },
                        onSelect = { selectedVendor = it }
                    )
                }
                if (invoices.isNotEmpty()) {
                    SimpleDropdownSelector(
                        label = s.linkedInvoiceOptional,
                        options = listOf<InvoiceWithDetails?>(null) + invoices,
                        selectedOption = selectedInvoice,
                        optionLabel = { inv ->
                            inv?.let { "${it.invoice.invoiceNumber} - ${it.invoice.customerNameSnapshot}" } ?: s.noLinkedInvoice
                        },
                        onSelect = { inv ->
                            selectedInvoice = inv
                            if (inv != null && jobRef.isBlank()) jobRef = inv.invoice.invoiceNumber
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text(s.quantity) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitCost,
                        onValueChange = { unitCost = it },
                        label = { Text(s.unitCost) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = KhedemtiColors.AmberContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(s.totalCost, style = MaterialTheme.typography.labelMedium, color = Color(0xFF78350F))
                        Text(
                            Formatters.money(total, currency),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = KhedemtiColors.Amber
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isAmortizable, onCheckedChange = { isAmortizable = it })
                    Text(s.isAmortizableMaterial, style = MaterialTheme.typography.bodySmall)
                }
                if (isAmortizable) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = usefulLifeMonths,
                            onValueChange = { usefulLifeMonths = it },
                            label = { Text(s.usefulLifeMonths) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = salvageValue,
                            onValueChange = { salvageValue = it },
                            label = { Text(s.salvageValue) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = KhedemtiColors.IndigoContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.monthlyAmortization, style = MaterialTheme.typography.labelMedium, color = KhedemtiColors.Indigo)
                            Text(
                                Formatters.money(monthlyPreview, currency),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = KhedemtiColors.Indigo
                            )
                        }
                    }
                }
                OutlinedTextField(value = jobRef, onValueChange = { jobRef = it }, label = { Text(s.jobReference) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(s.notes) }, modifier = Modifier.fillMaxWidth())
                if (initial == null && selectedProduct != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = updateStock, onCheckedChange = { updateStock = it })
                        Text(s.updateStockOnBuy, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (itemName.isNotBlank() && qtyVal > 0) {
                        onSave(
                            ProductPurchaseEntity(
                                id = initial?.id ?: 0,
                                productId = selectedProduct?.id,
                                vendorId = selectedVendor?.id,
                                invoiceId = selectedInvoice?.invoice?.id,
                                jobRef = jobRef.trim(),
                                itemName = itemName.trim(),
                                category = category.trim(),
                                productType = selectedProduct?.productType ?: initial?.productType ?: com.khedemti.app.data.entity.ProductType.UNIT,
                                unit = unit.trim(),
                                quantity = qtyVal,
                                unitCost = costVal,
                                totalCost = total,
                                purchaseDate = initial?.purchaseDate ?: System.currentTimeMillis(),
                                isAmortizable = isAmortizable,
                                usefulLifeMonths = lifeVal,
                                salvageValue = salvageVal,
                                notes = notes.trim()
                            ),
                            updateStock
                        )
                    }
                }
            ) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun CategoryEditorDialog(
    initial: CategoryEntity?,
    onSave: (CategoryEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) s.addCategory else s.editCategory) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.category) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(s.description) }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        CategoryEntity(
                            id = initial?.id ?: 0,
                            name = name.trim(),
                            description = description.trim(),
                            type = initial?.type ?: CategoryType.PRODUCT,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                }
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun CustomerEditorDialog(
    initial: CustomerEntity?,
    onSave: (CustomerEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var city by remember { mutableStateOf(initial?.city ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) s.addCustomer else s.editCustomer) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.name) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(s.phone) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(s.email) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(s.address) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text(s.city) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(s.notes) }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            CustomerEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                phone = phone.trim(),
                                email = email.trim(),
                                address = address.trim(),
                                city = city.trim(),
                                notes = notes.trim()
                            )
                        )
                    }
                }
            ) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun VendorEditorDialog(
    initial: VendorEntity?,
    onSave: (VendorEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var companyName by remember { mutableStateOf(initial?.companyName ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Plomberie") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) s.addVendor else s.editVendor) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.name) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = companyName, onValueChange = { companyName = it }, label = { Text(s.companyName) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text(s.category) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(s.phone) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(s.email) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(s.address) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(s.notes) }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            VendorEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                companyName = companyName.trim(),
                                category = category.trim(),
                                phone = phone.trim(),
                                email = email.trim(),
                                address = address.trim(),
                                notes = notes.trim()
                            )
                        )
                    }
                }
            ) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}
