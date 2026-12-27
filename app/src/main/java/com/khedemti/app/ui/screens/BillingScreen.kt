package com.khedemti.app.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.khedemti.app.data.entity.CompanyProfileEntity
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.DeliveryNoteEntity
import com.khedemti.app.data.entity.DeliveryNoteItemEntity
import com.khedemti.app.data.entity.DeliveryNoteWithItems
import com.khedemti.app.data.entity.DevisEntity
import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.DevisStatus
import com.khedemti.app.data.entity.DevisWithItems
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceItemEntity
import com.khedemti.app.data.entity.InvoiceStatus
import com.khedemti.app.data.entity.InvoiceWithDetails
import com.khedemti.app.data.entity.LineItemType
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.PaymentMethod
import com.khedemti.app.data.entity.ProductEntity
import com.khedemti.app.data.entity.PurchaseOrderEntity
import com.khedemti.app.data.entity.PurchaseOrderItemEntity
import com.khedemti.app.data.entity.PurchaseOrderWithItems
import com.khedemti.app.domain.CostCalculator
import com.khedemti.app.ui.components.ConfirmDeleteDialog
import com.khedemti.app.ui.components.EmptyStateBox
import com.khedemti.app.ui.components.SearchField
import com.khedemti.app.ui.components.SimpleDropdownSelector
import com.khedemti.app.ui.components.StatusPill
import com.khedemti.app.ui.components.devisStatusColors
import com.khedemti.app.ui.components.devisStatusLabel
import com.khedemti.app.ui.components.invoiceStatusColors
import com.khedemti.app.ui.components.invoiceStatusLabel
import com.khedemti.app.ui.components.paymentMethodLabel
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors
import com.khedemti.app.ui.viewmodel.KhedemtiUiState
import com.khedemti.app.util.Formatters
import com.khedemti.app.util.PdfExporter

@Composable
fun BillingScreen(
    state: KhedemtiUiState,
    initialTab: Int = 0,
    onSaveDevis: (DevisEntity, List<DevisItemEntity>) -> Unit,
    onDeleteDevis: (DevisEntity) -> Unit,
    onConvertDevisToInvoice: (DevisWithItems, () -> Unit) -> Unit,
    onSaveDirectInvoice: (InvoiceEntity, List<InvoiceItemEntity>, Double, Double) -> Unit,
    onDeleteInvoice: (InvoiceEntity) -> Unit,
    onAddPayment: (PaymentEntity) -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    onSavePurchaseOrder: (PurchaseOrderEntity, List<PurchaseOrderItemEntity>) -> Unit = { _, _ -> },
    onDeletePurchaseOrder: (PurchaseOrderEntity) -> Unit = {},
    onSaveDeliveryNote: (DeliveryNoteEntity, List<DeliveryNoteItemEntity>) -> Unit = { _, _ -> },
    onCreateDeliveryNoteFromInvoice: (InvoiceWithDetails, () -> Unit) -> Unit = { _, _ -> },
    onDeleteDeliveryNote: (DeliveryNoteEntity) -> Unit = {}
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val currency = state.company.currencySymbol
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var searchQuery by remember { mutableStateOf("") }

    var showDevisBuilder by remember { mutableStateOf(false) }
    var editingDevis by remember { mutableStateOf<DevisWithItems?>(null) }

    var showDirectInvoiceBuilder by remember { mutableStateOf(false) }

    var payingInvoice by remember { mutableStateOf<InvoiceWithDetails?>(null) }
    var costBreakdownInvoice by remember { mutableStateOf<InvoiceWithDetails?>(null) }

    var showBlBuilder by remember { mutableStateOf(false) }
    var editingBl by remember { mutableStateOf<DeliveryNoteWithItems?>(null) }

    var showPoBuilder by remember { mutableStateOf(false) }
    var editingPo by remember { mutableStateOf<PurchaseOrderWithItems?>(null) }

    var pendingDeleteLabel by remember { mutableStateOf<String?>(null) }
    var pendingDeleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val invoiceMap = remember(state.invoices) { state.invoices.associateBy { it.invoice.id } }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = KhedemtiColors.Navy,
                edgePadding = 12.dp
            ) {
                listOf(s.tabDevis, s.tabInvoices, s.tabDeliveryNotes, s.tabPurchaseOrders, s.tabPayments).forEachIndexed { idx, title ->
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
                    val filtered = remember(state.devisList, searchQuery) {
                        state.devisList.filter {
                            searchQuery.isBlank() ||
                                it.devis.title.contains(searchQuery, ignoreCase = true) ||
                                it.devis.customerNameSnapshot.contains(searchQuery, ignoreCase = true) ||
                                it.devis.devisNumber.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateBox(Icons.Default.Description, s.noDataYet)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.devis.id }) { devisWithItems ->
                                val d = devisWithItems.devis
                                val (bg, fg) = devisStatusColors(d.status)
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
                                                d.devisNumber,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = KhedemtiColors.Navy,
                                                fontWeight = FontWeight.Bold
                                            )
                                            StatusPill(
                                                text = devisStatusLabel(d.status, s),
                                                containerColor = bg,
                                                contentColor = fg
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(d.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${d.customerNameSnapshot} • ${Formatters.dateMillis(d.createdAt)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = KhedemtiColors.TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(s.grandTotal, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                                Text(
                                                    Formatters.money(d.grandTotal, currency),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = KhedemtiColors.Navy
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(s.estimatedProfit, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                                Text(
                                                    Formatters.money(d.estimatedProfit, currency),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (d.estimatedProfit >= 0) KhedemtiColors.Emerald else KhedemtiColors.Crimson
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        HorizontalDivider(color = KhedemtiColors.BorderLight)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                IconButton(onClick = {
                                                    editingDevis = devisWithItems
                                                    showDevisBuilder = true
                                                }) {
                                                    Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                                }
                                                IconButton(onClick = {
                                                    val ok = PdfExporter.exportAndShareDevis(context, state.company, devisWithItems, s)
                                                    if (!ok) Toast.makeText(context, s.pdfExportError, Toast.LENGTH_SHORT).show()
                                                }) {
                                                    Icon(Icons.Default.PictureAsPdf, contentDescription = s.sharePdf, tint = KhedemtiColors.Amber)
                                                }
                                                IconButton(onClick = {
                                                    pendingDeleteLabel = "${d.devisNumber} - ${d.title}"
                                                    pendingDeleteAction = { onDeleteDevis(d) }
                                                }) {
                                                    Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                                }
                                            }
                                            if (d.status != DevisStatus.CONVERTED) {
                                                Button(
                                                    onClick = {
                                                        onConvertDevisToInvoice(devisWithItems) {
                                                            selectedTab = 1
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Emerald)
                                                ) {
                                                    Icon(Icons.Default.Transform, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(s.convertToInvoice, style = MaterialTheme.typography.labelMedium)
                                                }
                                            } else {
                                                StatusPill(
                                                    text = s.converted,
                                                    containerColor = KhedemtiColors.IndigoContainer,
                                                    contentColor = KhedemtiColors.Indigo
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
                    val filtered = remember(state.invoices, searchQuery) {
                        state.invoices.filter {
                            searchQuery.isBlank() ||
                                it.invoice.title.contains(searchQuery, ignoreCase = true) ||
                                it.invoice.customerNameSnapshot.contains(searchQuery, ignoreCase = true) ||
                                it.invoice.invoiceNumber.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateBox(Icons.AutoMirrored.Filled.ReceiptLong, s.noDataYet)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.invoice.id }) { details ->
                                val inv = details.invoice
                                val computedStatus = CostCalculator.computeInvoiceStatus(inv.grandTotal, inv.paidAmount, inv.dueDate)
                                val (bg, fg) = invoiceStatusColors(computedStatus)
                                val remaining = (inv.grandTotal - inv.paidAmount).coerceAtLeast(0.0)
                                val progress = if (inv.grandTotal > 0.0) (inv.paidAmount / inv.grandTotal).toFloat().coerceIn(0f, 1f) else 0f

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
                                                inv.invoiceNumber,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = KhedemtiColors.Navy,
                                                fontWeight = FontWeight.Bold
                                            )
                                            StatusPill(
                                                text = invoiceStatusLabel(computedStatus, s),
                                                containerColor = bg,
                                                contentColor = fg
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(inv.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${inv.customerNameSnapshot} • ${s.dueDate}: ${Formatters.dateMillis(inv.dueDate)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = KhedemtiColors.TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            color = if (computedStatus == InvoiceStatus.PAID) KhedemtiColors.Emerald else KhedemtiColors.Amber,
                                            trackColor = KhedemtiColors.BorderLight,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(s.grandTotal, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                                Text(Formatters.money(inv.grandTotal, currency), fontWeight = FontWeight.Bold)
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(s.paidAmount, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                                Text(Formatters.money(inv.paidAmount, currency), fontWeight = FontWeight.Bold, color = KhedemtiColors.Emerald)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(s.remainingBalance, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                                Text(
                                                    Formatters.money(remaining, currency),
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (remaining > 0.01) KhedemtiColors.Crimson else KhedemtiColors.Emerald
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        HorizontalDivider(color = KhedemtiColors.BorderLight)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row {
                                                IconButton(onClick = { costBreakdownInvoice = details }) {
                                                    Icon(Icons.Default.Analytics, contentDescription = s.invoiceCostAnalysis, tint = KhedemtiColors.Indigo)
                                                }
                                                IconButton(onClick = {
                                                    onCreateDeliveryNoteFromInvoice(details) {
                                                        selectedTab = 2
                                                    }
                                                }) {
                                                    Icon(Icons.Default.LocalShipping, contentDescription = s.createBlFromInvoice, tint = KhedemtiColors.Emerald)
                                                }
                                                IconButton(onClick = {
                                                    val ok = PdfExporter.exportAndShareInvoice(context, state.company, details, s)
                                                    if (!ok) Toast.makeText(context, s.pdfExportError, Toast.LENGTH_SHORT).show()
                                                }) {
                                                    Icon(Icons.Default.PictureAsPdf, contentDescription = s.sharePdf, tint = KhedemtiColors.Amber)
                                                }
                                                IconButton(onClick = {
                                                    pendingDeleteLabel = "${inv.invoiceNumber} - ${inv.title}"
                                                    pendingDeleteAction = { onDeleteInvoice(inv) }
                                                }) {
                                                    Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                                }
                                            }
                                            if (remaining > 0.01) {
                                                Button(
                                                    onClick = { payingInvoice = details },
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Navy)
                                                ) {
                                                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(s.recordPayment, style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    DeliveryNotesListTab(
                        notes = state.deliveryNotes,
                        searchQuery = searchQuery,
                        currency = currency,
                        onEdit = {
                            editingBl = it
                            showBlBuilder = true
                        },
                        onDelete = { bl ->
                            pendingDeleteLabel = "${bl.blNumber} - ${bl.title}"
                            pendingDeleteAction = { onDeleteDeliveryNote(bl) }
                        }
                    )
                }

                3 -> {
                    PurchaseOrdersListTab(
                        orders = state.purchaseOrders,
                        searchQuery = searchQuery,
                        currency = currency,
                        onEdit = {
                            editingPo = it
                            showPoBuilder = true
                        },
                        onDelete = { po ->
                            pendingDeleteLabel = "${po.orderNumber} - ${po.title}"
                            pendingDeleteAction = { onDeletePurchaseOrder(po) }
                        }
                    )
                }

                4 -> {
                    val filtered = remember(state.payments, invoiceMap, searchQuery) {
                        state.payments.filter { p ->
                            val inv = invoiceMap[p.invoiceId]?.invoice
                            searchQuery.isBlank() ||
                                p.reference.contains(searchQuery, ignoreCase = true) ||
                                (inv?.invoiceNumber?.contains(searchQuery, ignoreCase = true) == true) ||
                                (inv?.customerNameSnapshot?.contains(searchQuery, ignoreCase = true) == true)
                        }
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateBox(Icons.Default.Payments, s.noPaymentsYet)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { payment ->
                                val inv = invoiceMap[payment.invoiceId]?.invoice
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
                                            Text(
                                                "${inv?.invoiceNumber ?: "#${payment.invoiceId}"} • ${inv?.customerNameSnapshot ?: ""}",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                listOf(
                                                    Formatters.dateMillis(payment.paymentDate),
                                                    paymentMethodLabel(payment.method, s),
                                                    payment.reference
                                                ).filter { it.isNotBlank() }.joinToString(" • "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = KhedemtiColors.TextSecondary
                                            )
                                            if (payment.notes.isNotBlank()) {
                                                Text(payment.notes, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                "+${Formatters.money(payment.amount, currency)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = KhedemtiColors.Emerald
                                            )
                                            IconButton(onClick = {
                                                pendingDeleteLabel = Formatters.money(payment.amount, currency)
                                                pendingDeleteAction = { onDeletePayment(payment) }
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
        }

        if (selectedTab in 0..3) {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> {
                            editingDevis = null
                            showDevisBuilder = true
                        }
                        1 -> showDirectInvoiceBuilder = true
                        2 -> {
                            editingBl = null
                            showBlBuilder = true
                        }
                        3 -> {
                            editingPo = null
                            showPoBuilder = true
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
    }

    if (showDevisBuilder) {
        QuoteOrInvoiceBuilderDialog(
            isInvoiceMode = false,
            initialDevis = editingDevis,
            customers = state.customers,
            products = state.products,
            company = state.company,
            onSaveDevis = { devis, items ->
                onSaveDevis(devis, items)
                showDevisBuilder = false
            },
            onSaveInvoice = { _, _, _, _ -> },
            onDismiss = { showDevisBuilder = false }
        )
    }

    if (showDirectInvoiceBuilder) {
        QuoteOrInvoiceBuilderDialog(
            isInvoiceMode = true,
            initialDevis = null,
            customers = state.customers,
            products = state.products,
            company = state.company,
            onSaveDevis = { _, _ -> },
            onSaveInvoice = { inv, items, hrs, rate ->
                onSaveDirectInvoice(inv, items, hrs, rate)
                showDirectInvoiceBuilder = false
            },
            onDismiss = { showDirectInvoiceBuilder = false }
        )
    }

    if (showBlBuilder) {
        DeliveryNoteBuilderDialog(
            initialNote = editingBl,
            customers = state.customers,
            products = state.products,
            currency = currency,
            onSave = { bl, items ->
                onSaveDeliveryNote(bl, items)
                showBlBuilder = false
            },
            onDismiss = { showBlBuilder = false }
        )
    }

    if (showPoBuilder) {
        PurchaseOrderBuilderDialog(
            initialOrder = editingPo,
            vendors = state.vendors,
            products = state.products,
            currency = currency,
            onSave = { po, items ->
                onSavePurchaseOrder(po, items)
                showPoBuilder = false
            },
            onDismiss = { showPoBuilder = false }
        )
    }

    costBreakdownInvoice?.let { invDetails ->
        InvoiceCostBreakdownDialog(
            invoiceDetails = invDetails,
            purchases = state.purchases,
            totalInvoiceCount = state.invoices.size.coerceAtLeast(1),
            currency = currency,
            onDismiss = { costBreakdownInvoice = null }
        )
    }

    payingInvoice?.let { invDetails ->
        RecordPaymentDialog(
            invoiceDetails = invDetails,
            currency = currency,
            onSave = { payment ->
                onAddPayment(payment)
                payingInvoice = null
            },
            onDismiss = { payingInvoice = null }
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
private fun QuoteOrInvoiceBuilderDialog(
    isInvoiceMode: Boolean,
    initialDevis: DevisWithItems?,
    customers: List<CustomerEntity>,
    products: List<ProductEntity>,
    company: CompanyProfileEntity,
    onSaveDevis: (DevisEntity, List<DevisItemEntity>) -> Unit,
    onSaveInvoice: (InvoiceEntity, List<InvoiceItemEntity>, Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val currency = company.currencySymbol

    var selectedCustomer by remember {
        mutableStateOf(customers.firstOrNull { it.id == initialDevis?.devis?.customerId })
    }
    var customCustomerName by remember { mutableStateOf(initialDevis?.devis?.customerNameSnapshot ?: "") }
    var title by remember { mutableStateOf(initialDevis?.devis?.title ?: "") }
    var description by remember { mutableStateOf(initialDevis?.devis?.description ?: "") }
    var status by remember { mutableStateOf(initialDevis?.devis?.status ?: DevisStatus.DRAFT) }

    var laborHours by remember { mutableStateOf(initialDevis?.devis?.laborHours?.toString() ?: "4") }
    var laborRate by remember {
        mutableStateOf(
            (initialDevis?.devis?.laborRate ?: company.defaultHourlyLaborRate).toString()
        )
    }
    var extraExpenses by remember { mutableStateOf(initialDevis?.devis?.extraExpenses?.toString() ?: "0") }
    var discount by remember { mutableStateOf(initialDevis?.devis?.discount?.toString() ?: "0") }
    var taxRate by remember { mutableStateOf((initialDevis?.devis?.taxRate ?: company.defaultTaxRate).toString()) }
    var notes by remember {
        mutableStateOf(
            initialDevis?.devis?.notes ?: if (isInvoiceMode) company.invoiceNotes else company.devisNotes
        )
    }

    val lineItems = remember {
        mutableStateListOf<DevisItemEntity>().apply {
            initialDevis?.items?.let { addAll(it) }
        }
    }

    var showAddProductLine by remember { mutableStateOf(false) }
    var showAddCustomLine by remember { mutableStateOf(false) }
    var editingLineIndex by remember { mutableStateOf<Int?>(null) }

    val calc = CostCalculator.calculateQuote(
        items = lineItems.toList(),
        laborHours = laborHours.toDoubleOrNull() ?: 0.0,
        laborRate = laborRate.toDoubleOrNull() ?: 0.0,
        extraExpenses = extraExpenses.toDoubleOrNull() ?: 0.0,
        discount = discount.toDoubleOrNull() ?: 0.0,
        taxRate = taxRate.toDoubleOrNull() ?: 0.0
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isInvoiceMode) s.newInvoice else s.devisBuilder) },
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

                if (!isInvoiceMode) {
                    SimpleDropdownSelector(
                        label = s.status,
                        options = DevisStatus.all,
                        selectedOption = status,
                        optionLabel = { devisStatusLabel(it, s) },
                        onSelect = { status = it }
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.description) },
                    modifier = Modifier.fillMaxWidth()
                )

                // Line items section
                Text(s.lineItems, style = MaterialTheme.typography.titleSmall, color = KhedemtiColors.Navy)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (products.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                editingLineIndex = null
                                showAddProductLine = true
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text("+ ${s.addProductLine}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            editingLineIndex = null
                            showAddCustomLine = true
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text("+ ${s.addCustomLine}", style = MaterialTheme.typography.labelSmall)
                    }
                }

                lineItems.forEachIndexed { idx, item ->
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
                                val dimSuffix = if (item.dimensionLength != null && item.dimensionWidth != null) {
                                    " (${Formatters.number(item.dimensionLength)}m × ${Formatters.number(item.dimensionWidth)}m)"
                                } else {
                                    ""
                                }
                                Text("${item.description}$dimSuffix", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${Formatters.number(item.quantity)} ${item.unit} × ${Formatters.money(item.unitPrice, currency)} = ${Formatters.money(item.quantity * item.unitPrice, currency)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KhedemtiColors.TextSecondary
                                )
                            }
                            IconButton(onClick = {
                                editingLineIndex = idx
                                if (item.productId != null && products.isNotEmpty()) {
                                    showAddProductLine = true
                                } else {
                                    showAddCustomLine = true
                                }
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { lineItems.removeAt(idx) }) {
                                Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Labor & extras
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = laborHours,
                        onValueChange = { laborHours = it },
                        label = { Text(s.laborHours) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = laborRate,
                        onValueChange = { laborRate = it },
                        label = { Text(s.laborRate) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = extraExpenses,
                        onValueChange = { extraExpenses = it },
                        label = { Text(s.extraExpenses) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discount,
                        onValueChange = { discount = it },
                        label = { Text(s.discount) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = taxRate,
                    onValueChange = { taxRate = it },
                    label = { Text(s.tax) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                // Live Cost & Margin Calculation Summary Card
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = KhedemtiColors.NavyContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SummaryRow(s.materialsBillable, Formatters.money(calc.materialsTotal, currency))
                        SummaryRow(s.laborTotal, Formatters.money(calc.laborTotal, currency))
                        SummaryRow(s.subtotal, Formatters.money(calc.subtotal, currency))
                        if (calc.taxAmount > 0) {
                            SummaryRow(s.tax, Formatters.money(calc.taxAmount, currency))
                        }
                        HorizontalDivider(color = KhedemtiColors.Navy.copy(alpha = 0.2f))
                        SummaryRow(s.grandTotal, Formatters.money(calc.grandTotal, currency), bold = true, valueColor = KhedemtiColors.Navy)
                        SummaryRow(s.materialsCostInternal, Formatters.money(calc.totalInternalCost, currency), valueColor = KhedemtiColors.Amber)
                        SummaryRow(
                            "${s.estimatedProfit} (${Formatters.percent(calc.profitMarginPercent)})",
                            Formatters.money(calc.estimatedProfit, currency),
                            bold = true,
                            valueColor = if (calc.estimatedProfit >= 0) KhedemtiColors.Emerald else KhedemtiColors.Crimson
                        )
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
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        val hrs = laborHours.toDoubleOrNull() ?: 0.0
                        val rate = laborRate.toDoubleOrNull() ?: 0.0
                        val extra = extraExpenses.toDoubleOrNull() ?: 0.0
                        val disc = discount.toDoubleOrNull() ?: 0.0
                        val tax = taxRate.toDoubleOrNull() ?: 0.0
                        if (!isInvoiceMode) {
                            onSaveDevis(
                                DevisEntity(
                                    id = initialDevis?.devis?.id ?: 0,
                                    devisNumber = initialDevis?.devis?.devisNumber ?: "",
                                    customerId = selectedCustomer?.id,
                                    customerNameSnapshot = selectedCustomer?.name ?: customCustomerName.trim(),
                                    title = title.trim(),
                                    description = description.trim(),
                                    createdAt = initialDevis?.devis?.createdAt ?: System.currentTimeMillis(),
                                    validUntil = initialDevis?.devis?.validUntil ?: (System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000),
                                    status = status,
                                    laborHours = hrs,
                                    laborRate = rate,
                                    extraExpenses = extra,
                                    discount = disc,
                                    taxRate = tax,
                                    notes = notes.trim()
                                ),
                                lineItems.toList()
                            )
                        } else {
                            val invItems = lineItems.map {
                                InvoiceItemEntity(
                                    productId = it.productId,
                                    itemType = it.itemType,
                                    productType = it.productType,
                                    description = it.description,
                                    unit = it.unit,
                                    dimensionLength = it.dimensionLength,
                                    dimensionWidth = it.dimensionWidth,
                                    quantity = it.quantity,
                                    costUnitPrice = it.costUnitPrice,
                                    unitPrice = it.unitPrice
                                )
                            }
                            onSaveInvoice(
                                InvoiceEntity(
                                    invoiceNumber = "",
                                    customerId = selectedCustomer?.id,
                                    customerNameSnapshot = selectedCustomer?.name ?: customCustomerName.trim(),
                                    title = title.trim(),
                                    extraExpenses = extra,
                                    discount = disc,
                                    taxRate = tax,
                                    notes = notes.trim()
                                ),
                                invItems,
                                hrs,
                                rate
                            )
                        }
                    }
                }
            ) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )

    if (showAddProductLine) {
        val existingItem = editingLineIndex?.let { lineItems.getOrNull(it) }
        AddProductLineDialog(
            products = products,
            currency = currency,
            initialItem = existingItem,
            onAdd = { updated ->
                val editIdx = editingLineIndex
                if (editIdx != null && editIdx in lineItems.indices) {
                    lineItems[editIdx] = updated
                } else {
                    lineItems.add(updated)
                }
                showAddProductLine = false
                editingLineIndex = null
            },
            onDismiss = {
                showAddProductLine = false
                editingLineIndex = null
            }
        )
    }

    if (showAddCustomLine) {
        val existingItem = editingLineIndex?.let { lineItems.getOrNull(it) }
        AddCustomLineDialog(
            initialItem = existingItem,
            onAdd = { updated ->
                val editIdx = editingLineIndex
                if (editIdx != null && editIdx in lineItems.indices) {
                    lineItems[editIdx] = updated
                } else {
                    lineItems.add(updated)
                }
                showAddCustomLine = false
                editingLineIndex = null
            },
            onDismiss = {
                showAddCustomLine = false
                editingLineIndex = null
            }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false, valueColor: Color = KhedemtiColors.TextPrimary) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = KhedemtiColors.TextPrimary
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
private fun AddProductLineDialog(
    products: List<ProductEntity>,
    currency: String,
    initialItem: DevisItemEntity? = null,
    onAdd: (DevisItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var selected by remember {
        mutableStateOf(
            products.firstOrNull { it.id == initialItem?.productId } ?: products.firstOrNull()
        )
    }
    var quantity by remember { mutableStateOf(initialItem?.quantity?.toString() ?: "1") }
    var lengthStr by remember { mutableStateOf(initialItem?.dimensionLength?.toString() ?: "") }
    var widthStr by remember { mutableStateOf(initialItem?.dimensionWidth?.toString() ?: "") }
    var customPrice by remember {
        mutableStateOf((initialItem?.unitPrice ?: products.firstOrNull()?.sellingPrice ?: 0.0).toString())
    }

    val selectedType = selected?.productType ?: initialItem?.productType ?: com.khedemti.app.data.entity.ProductType.UNIT
    val isArea = selectedType == com.khedemti.app.data.entity.ProductType.AREA
    val isLength = selectedType == com.khedemti.app.data.entity.ProductType.LENGTH
    val lenVal = lengthStr.toDoubleOrNull()
    val widVal = widthStr.toDoubleOrNull()
    val computedQty = if (isArea && lenVal != null && widVal != null && lenVal > 0 && widVal > 0) {
        CostCalculator.roundCurrency(lenVal * widVal)
    } else {
        quantity.toDoubleOrNull() ?: 1.0
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialItem == null) s.addProductLine else s.editProductLine) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SimpleDropdownSelector(
                    label = s.tabProducts,
                    options = products,
                    selectedOption = selected,
                    optionLabel = { "${it.name} (${Formatters.money(it.sellingPrice, currency)}/${it.unit})" },
                    onSelect = {
                        selected = it
                        customPrice = it.sellingPrice.toString()
                        lengthStr = ""
                        widthStr = ""
                    }
                )
                selected?.let { prod ->
                    val (bg, fg) = com.khedemti.app.ui.components.productTypeColors(prod.productType)
                    StatusPill(
                        text = com.khedemti.app.ui.components.productTypeLabel(prod.productType, s),
                        containerColor = bg,
                        contentColor = fg
                    )
                }
                if (isArea) {
                    Text(s.useDimensionsHelper, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.Navy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = lengthStr,
                            onValueChange = {
                                lengthStr = it
                                val l = it.toDoubleOrNull()
                                val w = widthStr.toDoubleOrNull()
                                if (l != null && w != null) {
                                    quantity = CostCalculator.roundCurrency(l * w).toString()
                                }
                            },
                            label = { Text(s.lengthMeters) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = widthStr,
                            onValueChange = {
                                widthStr = it
                                val l = lengthStr.toDoubleOrNull()
                                val w = it.toDoubleOrNull()
                                if (l != null && w != null) {
                                    quantity = CostCalculator.roundCurrency(l * w).toString()
                                }
                            },
                            label = { Text(s.widthMeters) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = {
                            Text(
                                when {
                                    isArea -> "${s.calculatedArea} (${selected?.unit ?: "m²"})"
                                    isLength -> "${s.lengthMeters} (${selected?.unit ?: "m"})"
                                    else -> "${s.quantity} (${selected?.unit ?: "pcs"})"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customPrice,
                        onValueChange = { customPrice = it },
                        label = { Text("${s.sellingPrice}/${selected?.unit ?: "pcs"}") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                val sellVal = customPrice.toDoubleOrNull() ?: (selected?.sellingPrice ?: 0.0)
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = KhedemtiColors.NavyContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${Formatters.number(computedQty)} ${selected?.unit ?: ""}",
                            style = MaterialTheme.typography.labelMedium,
                            color = KhedemtiColors.Navy
                        )
                        Text(
                            Formatters.money(computedQty * sellVal, currency),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = KhedemtiColors.Navy
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val prod = selected ?: return@TextButton
                val sell = customPrice.toDoubleOrNull() ?: prod.sellingPrice
                onAdd(
                    DevisItemEntity(
                        id = initialItem?.id ?: 0,
                        devisId = initialItem?.devisId ?: 0,
                        productId = prod.id,
                        itemType = LineItemType.MATERIAL,
                        productType = prod.productType,
                        description = prod.name,
                        unit = prod.unit,
                        dimensionLength = if (isArea) lenVal else if (isLength) computedQty else null,
                        dimensionWidth = if (isArea) widVal else null,
                        quantity = computedQty,
                        costUnitPrice = prod.purchasePrice,
                        unitPrice = sell,
                        lineCost = CostCalculator.roundCurrency(computedQty * prod.purchasePrice),
                        lineTotal = CostCalculator.roundCurrency(computedQty * sell)
                    )
                )
            }) { Text(if (initialItem == null) s.add else s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun AddCustomLineDialog(
    initialItem: DevisItemEntity? = null,
    onAdd: (DevisItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var desc by remember { mutableStateOf(initialItem?.description ?: "") }
    var productType by remember { mutableStateOf(initialItem?.productType ?: com.khedemti.app.data.entity.ProductType.UNIT) }
    var unit by remember { mutableStateOf(initialItem?.unit ?: "pcs") }
    var lengthStr by remember { mutableStateOf(initialItem?.dimensionLength?.toString() ?: "") }
    var widthStr by remember { mutableStateOf(initialItem?.dimensionWidth?.toString() ?: "") }
    var qty by remember { mutableStateOf(initialItem?.quantity?.toString() ?: "1") }
    var cost by remember { mutableStateOf(initialItem?.costUnitPrice?.toString() ?: "0") }
    var price by remember { mutableStateOf(initialItem?.unitPrice?.toString() ?: "0") }

    val isArea = productType == com.khedemti.app.data.entity.ProductType.AREA
    val isLength = productType == com.khedemti.app.data.entity.ProductType.LENGTH

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialItem == null) s.addCustomLine else s.editCustomLine) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(s.description) }, modifier = Modifier.fillMaxWidth())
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
                if (isArea) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = lengthStr,
                            onValueChange = {
                                lengthStr = it
                                val l = it.toDoubleOrNull()
                                val w = widthStr.toDoubleOrNull()
                                if (l != null && w != null) qty = CostCalculator.roundCurrency(l * w).toString()
                            },
                            label = { Text(s.lengthMeters) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = widthStr,
                            onValueChange = {
                                widthStr = it
                                val l = lengthStr.toDoubleOrNull()
                                val w = it.toDoubleOrNull()
                                if (l != null && w != null) qty = CostCalculator.roundCurrency(l * w).toString()
                            },
                            label = { Text(s.widthMeters) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = {
                            Text(
                                when {
                                    isArea -> s.calculatedArea
                                    isLength -> s.lengthMeters
                                    else -> s.quantity
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text(s.unit) }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text(s.unitCost) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text(s.sellingPrice) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (desc.isNotBlank()) {
                    val q = qty.toDoubleOrNull() ?: 1.0
                    val c = cost.toDoubleOrNull() ?: 0.0
                    val p = price.toDoubleOrNull() ?: 0.0
                    onAdd(
                        DevisItemEntity(
                            id = initialItem?.id ?: 0,
                            devisId = initialItem?.devisId ?: 0,
                            productId = initialItem?.productId,
                            itemType = initialItem?.itemType ?: LineItemType.SERVICE,
                            productType = productType,
                            description = desc.trim(),
                            unit = unit.trim().ifBlank { com.khedemti.app.data.entity.ProductType.defaultUnit(productType) },
                            dimensionLength = if (isArea) lengthStr.toDoubleOrNull() else if (isLength) q else null,
                            dimensionWidth = if (isArea) widthStr.toDoubleOrNull() else null,
                            quantity = q,
                            costUnitPrice = c,
                            unitPrice = p,
                            lineCost = CostCalculator.roundCurrency(q * c),
                            lineTotal = CostCalculator.roundCurrency(q * p)
                        )
                    )
                }
            }) { Text(if (initialItem == null) s.add else s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun RecordPaymentDialog(
    invoiceDetails: InvoiceWithDetails,
    currency: String,
    onSave: (PaymentEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val inv = invoiceDetails.invoice
    val remaining = (inv.grandTotal - inv.paidAmount).coerceAtLeast(0.0)

    var amount by remember { mutableStateOf(remaining.toString()) }
    var method by remember { mutableStateOf(PaymentMethod.CASH) }
    var reference by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${s.recordPayment} (${inv.invoiceNumber})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "${s.remainingBalance}: ${Formatters.money(remaining, currency)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = KhedemtiColors.Navy
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(s.paymentAmount) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                SimpleDropdownSelector(
                    label = s.paymentMethod,
                    options = PaymentMethod.all,
                    selectedOption = method,
                    optionLabel = { paymentMethodLabel(it, s) },
                    onSelect = { method = it }
                )
                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    label = { Text(s.paymentReference) },
                    modifier = Modifier.fillMaxWidth()
                )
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
                val amt = amount.toDoubleOrNull() ?: 0.0
                if (amt > 0.0) {
                    onSave(
                        PaymentEntity(
                            invoiceId = inv.id,
                            amount = amt,
                            paymentDate = System.currentTimeMillis(),
                            method = method,
                            reference = reference.trim(),
                            notes = notes.trim()
                        )
                    )
                }
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}
