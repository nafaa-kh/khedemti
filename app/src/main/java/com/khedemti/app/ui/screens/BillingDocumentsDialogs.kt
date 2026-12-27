package com.khedemti.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.DeliveryNoteEntity
import com.khedemti.app.data.entity.DeliveryNoteItemEntity
import com.khedemti.app.data.entity.DeliveryNoteStatus
import com.khedemti.app.data.entity.DeliveryNoteWithItems
import com.khedemti.app.data.entity.InvoiceWithDetails
import com.khedemti.app.data.entity.ProductEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.ProductType
import com.khedemti.app.data.entity.PurchaseOrderEntity
import com.khedemti.app.data.entity.PurchaseOrderItemEntity
import com.khedemti.app.data.entity.PurchaseOrderStatus
import com.khedemti.app.data.entity.PurchaseOrderWithItems
import com.khedemti.app.data.entity.VendorEntity
import com.khedemti.app.domain.CostCalculator
import com.khedemti.app.ui.components.EmptyStateBox
import com.khedemti.app.ui.components.SimpleDropdownSelector
import com.khedemti.app.ui.components.StatusPill
import com.khedemti.app.ui.i18n.AppStrings
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors
import com.khedemti.app.util.Formatters

fun poStatusLabel(status: String, s: AppStrings): String = when (status) {
    PurchaseOrderStatus.SENT -> s.poSent
    PurchaseOrderStatus.RECEIVED -> s.poReceived
    PurchaseOrderStatus.CANCELLED -> s.poCancelled
    else -> s.poDraft
}

fun poStatusColors(status: String): Pair<Color, Color> = when (status) {
    PurchaseOrderStatus.RECEIVED -> KhedemtiColors.EmeraldContainer to KhedemtiColors.Emerald
    PurchaseOrderStatus.SENT -> KhedemtiColors.AmberContainer to KhedemtiColors.Amber
    PurchaseOrderStatus.CANCELLED -> KhedemtiColors.CrimsonContainer to KhedemtiColors.Crimson
    else -> KhedemtiColors.NavyContainer to KhedemtiColors.Navy
}

fun blStatusLabel(status: String, s: AppStrings): String = when (status) {
    DeliveryNoteStatus.DELIVERED -> s.blDelivered
    DeliveryNoteStatus.SIGNED -> s.blSigned
    DeliveryNoteStatus.CANCELLED -> s.blCancelled
    else -> s.blPrepared
}

fun blStatusColors(status: String): Pair<Color, Color> = when (status) {
    DeliveryNoteStatus.SIGNED -> KhedemtiColors.EmeraldContainer to KhedemtiColors.Emerald
    DeliveryNoteStatus.DELIVERED -> KhedemtiColors.IndigoContainer to KhedemtiColors.Indigo
    DeliveryNoteStatus.CANCELLED -> KhedemtiColors.CrimsonContainer to KhedemtiColors.Crimson
    else -> KhedemtiColors.AmberContainer to KhedemtiColors.Amber
}

@Composable
fun InvoiceCostBreakdownDialog(
    invoiceDetails: InvoiceWithDetails,
    purchases: List<ProductPurchaseEntity>,
    totalInvoiceCount: Int,
    currency: String,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val breakdown = remember(invoiceDetails, purchases, totalInvoiceCount) {
        CostCalculator.calculateInvoiceCostBreakdown(
            invoiceWithDetails = invoiceDetails,
            purchases = purchases,
            totalInvoiceCount = totalInvoiceCount
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${s.invoiceCostAnalysis} • ${breakdown.invoiceNumber}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${invoiceDetails.invoice.title} (${breakdown.customerName})",
                    style = MaterialTheme.typography.titleSmall,
                    color = KhedemtiColors.Navy
                )
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = KhedemtiColors.SlateBg)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CostRow(s.subtotal, Formatters.money(breakdown.invoiceSubtotal, currency))
                        CostRow(s.grandTotal, Formatters.money(breakdown.invoiceGrandTotal, currency), bold = true)
                        HorizontalDivider(color = KhedemtiColors.BorderLight)
                        CostRow(s.cost, Formatters.money(breakdown.directItemsCost, currency))
                        CostRow(s.linkedPurchases, Formatters.money(breakdown.linkedPurchasesCost, currency))
                        CostRow(s.laborTotal, Formatters.money(breakdown.laborTotal, currency))
                        CostRow(s.extraExpenses, Formatters.money(breakdown.extraExpenses, currency))
                        CostRow(s.allocatedAmortization, Formatters.money(breakdown.allocatedAmortization, currency))
                        HorizontalDivider(color = KhedemtiColors.BorderLight)
                        CostRow(
                            s.totalCosts,
                            Formatters.money(breakdown.totalCost, currency),
                            bold = true,
                            valueColor = KhedemtiColors.Amber
                        )
                        CostRow(
                            "${s.invoiceNetProfit} (${Formatters.percent(breakdown.marginPercent)})",
                            Formatters.money(breakdown.netBenefit, currency),
                            bold = true,
                            valueColor = if (breakdown.netBenefit >= 0) KhedemtiColors.Emerald else KhedemtiColors.Crimson
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.close, fontWeight = FontWeight.Bold) }
        }
    )
}

@Composable
private fun CostRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = KhedemtiColors.TextPrimary
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = valueColor
        )
    }
}

@Composable
fun DeliveryNotesListTab(
    notes: List<DeliveryNoteWithItems>,
    searchQuery: String,
    currency: String,
    onEdit: (DeliveryNoteWithItems) -> Unit,
    onDelete: (DeliveryNoteEntity) -> Unit
) {
    val s = LocalAppStrings.current
    val filtered = remember(notes, searchQuery) {
        notes.filter {
            searchQuery.isBlank() ||
                it.deliveryNote.blNumber.contains(searchQuery, ignoreCase = true) ||
                it.deliveryNote.title.contains(searchQuery, ignoreCase = true) ||
                it.deliveryNote.customerNameSnapshot.contains(searchQuery, ignoreCase = true)
        }
    }
    if (filtered.isEmpty()) {
        EmptyStateBox(Icons.Default.LocalShipping, s.noDataYet)
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.deliveryNote.id }) { blWithItems ->
                val bl = blWithItems.deliveryNote
                val (bg, fg) = blStatusColors(bl.status)
                val totalVal = blWithItems.items.sumOf { it.lineTotal }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                bl.blNumber,
                                style = MaterialTheme.typography.labelMedium,
                                color = KhedemtiColors.Navy,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(text = blStatusLabel(bl.status, s), containerColor = bg, contentColor = fg)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(bl.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${bl.customerNameSnapshot} • ${Formatters.dateMillis(bl.deliveryDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KhedemtiColors.TextSecondary
                        )
                        if (bl.deliveryAddress.isNotBlank()) {
                            Text(bl.deliveryAddress, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${blWithItems.items.size} ${s.lineItems} • ${Formatters.money(totalVal, currency)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = KhedemtiColors.Navy
                            )
                            Row {
                                IconButton(onClick = { onEdit(blWithItems) }) {
                                    Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                }
                                IconButton(onClick = { onDelete(bl) }) {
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

@Composable
fun PurchaseOrdersListTab(
    orders: List<PurchaseOrderWithItems>,
    searchQuery: String,
    currency: String,
    onEdit: (PurchaseOrderWithItems) -> Unit,
    onDelete: (PurchaseOrderEntity) -> Unit
) {
    val s = LocalAppStrings.current
    val filtered = remember(orders, searchQuery) {
        orders.filter {
            searchQuery.isBlank() ||
                it.order.orderNumber.contains(searchQuery, ignoreCase = true) ||
                it.order.title.contains(searchQuery, ignoreCase = true) ||
                it.order.vendorNameSnapshot.contains(searchQuery, ignoreCase = true)
        }
    }
    if (filtered.isEmpty()) {
        EmptyStateBox(Icons.Default.ShoppingBag, s.noDataYet)
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.order.id }) { poWithItems ->
                val po = poWithItems.order
                val (bg, fg) = poStatusColors(po.status)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                po.orderNumber,
                                style = MaterialTheme.typography.labelMedium,
                                color = KhedemtiColors.Navy,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(text = poStatusLabel(po.status, s), containerColor = bg, contentColor = fg)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(po.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${po.vendorNameSnapshot} • ${Formatters.dateMillis(po.orderDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KhedemtiColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${poWithItems.items.size} ${s.lineItems} • ${Formatters.money(po.grandTotal, currency)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = KhedemtiColors.Navy
                            )
                            Row {
                                IconButton(onClick = { onEdit(poWithItems) }) {
                                    Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                }
                                IconButton(onClick = { onDelete(po) }) {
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

@Composable
fun DeliveryNoteBuilderDialog(
    initialNote: DeliveryNoteWithItems?,
    customers: List<CustomerEntity>,
    products: List<ProductEntity>,
    currency: String,
    onSave: (DeliveryNoteEntity, List<DeliveryNoteItemEntity>) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var selectedCustomer by remember {
        mutableStateOf(customers.firstOrNull { it.id == initialNote?.deliveryNote?.customerId })
    }
    var customCustomerName by remember { mutableStateOf(initialNote?.deliveryNote?.customerNameSnapshot ?: "") }
    var title by remember { mutableStateOf(initialNote?.deliveryNote?.title ?: "") }
    var address by remember { mutableStateOf(initialNote?.deliveryNote?.deliveryAddress ?: "") }
    var status by remember { mutableStateOf(initialNote?.deliveryNote?.status ?: DeliveryNoteStatus.PREPARED) }
    var notes by remember { mutableStateOf(initialNote?.deliveryNote?.notes ?: "") }
    val items = remember {
        mutableStateListOf<DeliveryNoteItemEntity>().apply {
            initialNote?.items?.let { addAll(it) }
        }
    }
    var showAddLine by remember { mutableStateOf(false) }
    var editingLineIndex by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialNote == null) s.newDeliveryNote else s.editDeliveryNote) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (customers.isNotEmpty()) {
                    SimpleDropdownSelector(
                        label = s.customer,
                        options = customers,
                        selectedOption = selectedCustomer,
                        optionLabel = { it.name },
                        onSelect = {
                            selectedCustomer = it
                            customCustomerName = it.name
                            if (address.isBlank()) address = it.address
                        }
                    )
                } else {
                    OutlinedTextField(
                        value = customCustomerName,
                        onValueChange = { customCustomerName = it },
                        label = { Text(s.customer) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(s.workTitle) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(s.deliveryAddress) },
                    modifier = Modifier.fillMaxWidth()
                )
                SimpleDropdownSelector(
                    label = s.status,
                    options = DeliveryNoteStatus.all,
                    selectedOption = status,
                    optionLabel = { blStatusLabel(it, s) },
                    onSelect = { status = it }
                )
                OutlinedButton(
                    onClick = {
                        editingLineIndex = null
                        showAddLine = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ ${s.lineItems}")
                }
                items.forEachIndexed { idx, item ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = KhedemtiColors.SlateBg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.description, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${Formatters.number(item.quantity)} ${item.unit} × ${Formatters.money(item.unitPrice, currency)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KhedemtiColors.TextSecondary
                                )
                            }
                            IconButton(onClick = {
                                editingLineIndex = idx
                                showAddLine = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { items.removeAt(idx) }) {
                                Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(s.notes) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank()) {
                    val base = initialNote?.deliveryNote ?: DeliveryNoteEntity(blNumber = "", title = title.trim())
                    onSave(
                        base.copy(
                            customerId = selectedCustomer?.id,
                            customerNameSnapshot = selectedCustomer?.name ?: customCustomerName.trim(),
                            title = title.trim(),
                            deliveryAddress = address.trim(),
                            status = status,
                            notes = notes.trim()
                        ),
                        items.toList()
                    )
                }
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )

    if (showAddLine) {
        val existing = editingLineIndex?.let { items.getOrNull(it) }
        SimpleDocumentLineDialog(
            products = products,
            initialProductId = existing?.productId,
            initialDescription = existing?.description ?: "",
            initialUnit = existing?.unit ?: "pcs",
            initialQuantity = existing?.quantity ?: 1.0,
            initialUnitPrice = existing?.unitPrice ?: 0.0,
            usePurchasePrice = false,
            currency = currency,
            onConfirm = { prodId, prodType, desc, unit, qty, price ->
                val newItem = DeliveryNoteItemEntity(
                    productId = prodId,
                    productType = prodType,
                    description = desc,
                    unit = unit,
                    quantity = qty,
                    unitPrice = price,
                    lineTotal = CostCalculator.roundCurrency(qty * price)
                )
                val editIdx = editingLineIndex
                if (editIdx != null && editIdx in items.indices) {
                    items[editIdx] = newItem
                } else {
                    items.add(newItem)
                }
                showAddLine = false
                editingLineIndex = null
            },
            onDismiss = {
                showAddLine = false
                editingLineIndex = null
            }
        )
    }
}

@Composable
fun PurchaseOrderBuilderDialog(
    initialOrder: PurchaseOrderWithItems?,
    vendors: List<VendorEntity>,
    products: List<ProductEntity>,
    currency: String,
    onSave: (PurchaseOrderEntity, List<PurchaseOrderItemEntity>) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var selectedVendor by remember {
        mutableStateOf(vendors.firstOrNull { it.id == initialOrder?.order?.vendorId })
    }
    var customVendorName by remember { mutableStateOf(initialOrder?.order?.vendorNameSnapshot ?: "") }
    var title by remember { mutableStateOf(initialOrder?.order?.title ?: "") }
    var status by remember { mutableStateOf(initialOrder?.order?.status ?: PurchaseOrderStatus.DRAFT) }
    var taxRate by remember { mutableStateOf((initialOrder?.order?.taxRate ?: 0.0).toString()) }
    var notes by remember { mutableStateOf(initialOrder?.order?.notes ?: "") }
    val items = remember {
        mutableStateListOf<PurchaseOrderItemEntity>().apply {
            initialOrder?.items?.let { addAll(it) }
        }
    }
    var showAddLine by remember { mutableStateOf(false) }
    var editingLineIndex by remember { mutableStateOf<Int?>(null) }

    val subtotal = CostCalculator.roundCurrency(items.sumOf { it.quantity * it.unitCost })
    val tax = CostCalculator.roundCurrency(subtotal * ((taxRate.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0) / 100.0))
    val grandTotal = CostCalculator.roundCurrency(subtotal + tax)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialOrder == null) s.newPurchaseOrder else s.editPurchaseOrder) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (vendors.isNotEmpty()) {
                    SimpleDropdownSelector(
                        label = s.vendor,
                        options = vendors,
                        selectedOption = selectedVendor,
                        optionLabel = { it.name },
                        onSelect = {
                            selectedVendor = it
                            customVendorName = it.name
                        }
                    )
                } else {
                    OutlinedTextField(
                        value = customVendorName,
                        onValueChange = { customVendorName = it },
                        label = { Text(s.vendor) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(s.workTitle) },
                    modifier = Modifier.fillMaxWidth()
                )
                SimpleDropdownSelector(
                    label = s.status,
                    options = PurchaseOrderStatus.all,
                    selectedOption = status,
                    optionLabel = { poStatusLabel(it, s) },
                    onSelect = { status = it }
                )
                OutlinedButton(
                    onClick = {
                        editingLineIndex = null
                        showAddLine = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ ${s.lineItems}")
                }
                items.forEachIndexed { idx, item ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = KhedemtiColors.SlateBg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.description, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${Formatters.number(item.quantity)} ${item.unit} × ${Formatters.money(item.unitCost, currency)} = ${Formatters.money(item.quantity * item.unitCost, currency)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KhedemtiColors.TextSecondary
                                )
                            }
                            IconButton(onClick = {
                                editingLineIndex = idx
                                showAddLine = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { items.removeAt(idx) }) {
                                Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = taxRate,
                    onValueChange = { taxRate = it },
                    label = { Text(s.tax) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                CostRow(s.grandTotal, Formatters.money(grandTotal, currency), bold = true, valueColor = KhedemtiColors.Navy)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(s.notes) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank()) {
                    val base = initialOrder?.order ?: PurchaseOrderEntity(orderNumber = "", title = title.trim())
                    onSave(
                        base.copy(
                            vendorId = selectedVendor?.id,
                            vendorNameSnapshot = selectedVendor?.name ?: customVendorName.trim(),
                            title = title.trim(),
                            status = status,
                            taxRate = taxRate.toDoubleOrNull() ?: 0.0,
                            notes = notes.trim()
                        ),
                        items.toList()
                    )
                }
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )

    if (showAddLine) {
        val existing = editingLineIndex?.let { items.getOrNull(it) }
        SimpleDocumentLineDialog(
            products = products,
            initialProductId = existing?.productId,
            initialDescription = existing?.description ?: "",
            initialUnit = existing?.unit ?: "pcs",
            initialQuantity = existing?.quantity ?: 1.0,
            initialUnitPrice = existing?.unitCost ?: 0.0,
            usePurchasePrice = true,
            currency = currency,
            onConfirm = { prodId, prodType, desc, unit, qty, price ->
                val newItem = PurchaseOrderItemEntity(
                    productId = prodId,
                    productType = prodType,
                    description = desc,
                    unit = unit,
                    quantity = qty,
                    unitCost = price,
                    lineTotal = CostCalculator.roundCurrency(qty * price)
                )
                val editIdx = editingLineIndex
                if (editIdx != null && editIdx in items.indices) {
                    items[editIdx] = newItem
                } else {
                    items.add(newItem)
                }
                showAddLine = false
                editingLineIndex = null
            },
            onDismiss = {
                showAddLine = false
                editingLineIndex = null
            }
        )
    }
}

@Composable
private fun SimpleDocumentLineDialog(
    products: List<ProductEntity>,
    initialProductId: Long?,
    initialDescription: String,
    initialUnit: String,
    initialQuantity: Double,
    initialUnitPrice: Double,
    usePurchasePrice: Boolean,
    currency: String,
    onConfirm: (Long?, String, String, String, Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var selectedProduct by remember { mutableStateOf(products.firstOrNull { it.id == initialProductId }) }
    var description by remember { mutableStateOf(initialDescription) }
    var unit by remember { mutableStateOf(initialUnit) }
    var qty by remember { mutableStateOf(initialQuantity.toString()) }
    var price by remember { mutableStateOf(initialUnitPrice.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialDescription.isBlank()) s.lineItems else s.edit) },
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
                        optionLabel = { "${it.name} (${Formatters.money(if (usePurchasePrice) it.purchasePrice else it.sellingPrice, currency)})" },
                        onSelect = {
                            selectedProduct = it
                            description = it.name
                            unit = it.unit
                            price = (if (usePurchasePrice) it.purchasePrice else it.sellingPrice).toString()
                        }
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.description) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = { Text(s.quantity) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text(s.unit) },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text(if (usePurchasePrice) s.purchasePrice else s.sellingPrice) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (description.isNotBlank()) {
                    onConfirm(
                        selectedProduct?.id,
                        selectedProduct?.productType ?: ProductType.UNIT,
                        description.trim(),
                        unit.ifBlank { "pcs" },
                        (qty.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.01),
                        (price.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    )
                }
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}
