package com.khedemti.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.khedemti.app.domain.CostCalculator
import com.khedemti.app.ui.components.KpiCard
import com.khedemti.app.ui.components.StatusPill
import com.khedemti.app.ui.components.invoiceStatusColors
import com.khedemti.app.ui.components.invoiceStatusLabel
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors
import com.khedemti.app.ui.viewmodel.KhedemtiUiState
import com.khedemti.app.util.Formatters
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max

@Composable
fun ReportsScreen(state: KhedemtiUiState) {
    val s = LocalAppStrings.current
    val currency = state.company.currencySymbol
    // 0 = Week, 1 = Month, 2 = Year, 3 = All
    var periodIndex by remember { mutableIntStateOf(3) }

    val cutoffMillis = remember(periodIndex) {
        val today = LocalDate.now()
        val zone = ZoneId.systemDefault()
        when (periodIndex) {
            0 -> today.minusDays(7).atStartOfDay(zone).toInstant().toEpochMilli()
            1 -> today.minusDays(30).atStartOfDay(zone).toInstant().toEpochMilli()
            2 -> today.minusYears(1).atStartOfDay(zone).toInstant().toEpochMilli()
            else -> 0L
        }
    }
    val cutoffEpochDay = remember(periodIndex) {
        val today = LocalDate.now()
        when (periodIndex) {
            0 -> today.minusDays(7).toEpochDay()
            1 -> today.minusDays(30).toEpochDay()
            2 -> today.minusYears(1).toEpochDay()
            else -> Long.MIN_VALUE
        }
    }

    val filteredInvoices = remember(state.invoices, cutoffMillis) {
        state.invoices.filter { it.invoice.issueDate >= cutoffMillis }
    }
    val filteredPayments = remember(state.payments, cutoffMillis) {
        state.payments.filter { it.paymentDate >= cutoffMillis }
    }
    val filteredPurchases = remember(state.purchases, cutoffMillis) {
        state.purchases.filter { it.purchaseDate >= cutoffMillis }
    }
    val filteredTasks = remember(state.tasks, cutoffEpochDay) {
        state.tasks.filter { it.scheduledEpochDay >= cutoffEpochDay }
    }

    val report = remember(filteredInvoices, filteredPayments, filteredPurchases, filteredTasks) {
        CostCalculator.buildFinancialReport(
            invoices = filteredInvoices.map { it.invoice },
            payments = filteredPayments,
            purchases = filteredPurchases,
            tasks = filteredTasks
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Period selector
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(s.periodWeek, s.periodMonth, s.periodYear, s.periodAll).forEachIndexed { idx, label ->
                    FilterChip(
                        selected = periodIndex == idx,
                        onClick = { periodIndex = idx },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Main KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        label = s.totalBilled,
                        value = Formatters.money(report.totalBilled, currency),
                        accentColor = KhedemtiColors.Navy,
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        label = s.totalCollected,
                        value = Formatters.money(report.totalCollected, currency),
                        accentColor = KhedemtiColors.Emerald,
                        icon = Icons.Default.Payments,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        label = s.totalCosts,
                        value = Formatters.money(report.totalCosts, currency),
                        accentColor = KhedemtiColors.Amber,
                        icon = Icons.Default.AccountBalanceWallet,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        label = s.realizedBenefit,
                        value = Formatters.money(report.realizedBenefit, currency),
                        subtitle = "${s.margin}: ${Formatters.percent(report.profitMarginPercent)}",
                        accentColor = if (report.realizedBenefit >= 0) KhedemtiColors.Emerald else KhedemtiColors.Crimson,
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Visual Revenue vs Costs vs Benefits Bar Chart
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(s.revenueVsCost, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(14.dp))
                    val bars = listOf(
                        Triple(s.totalBilled, report.totalBilled.coerceAtLeast(0.0), KhedemtiColors.Navy),
                        Triple(s.totalCollected, report.totalCollected.coerceAtLeast(0.0), KhedemtiColors.Emerald),
                        Triple(s.totalCosts, report.totalCosts.coerceAtLeast(0.0), KhedemtiColors.Amber),
                        Triple(
                            s.projectedBenefit,
                            report.projectedBenefit.coerceAtLeast(0.0),
                            KhedemtiColors.Indigo
                        )
                    )
                    val maxVal = max(1.0, bars.maxOf { it.second })

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val barCount = bars.size
                        val slotWidth = size.width / barCount
                        val barWidth = slotWidth * 0.48f
                        bars.forEachIndexed { idx, (_, value, color) ->
                            val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                            val h = (size.height - 12f) * ratio
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            val top = size.height - h
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, h.coerceAtLeast(6f)),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        bars.forEach { (label, value, color) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary, maxLines = 1)
                                Text(
                                    Formatters.number(value),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = color,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Costs Breakdown
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.costsBreakdown, style = MaterialTheme.typography.titleMedium)
                    ReportLine(s.invoiceMaterialsCost, Formatters.money(report.totalInvoiceMaterialsCost, currency))
                    ReportLine(s.directPurchasesCost, Formatters.money(report.totalDirectPurchasesCost, currency))
                    ReportLine(s.extraExpenses, Formatters.money(report.totalExtraExpenses, currency))
                    HorizontalDivider(color = KhedemtiColors.BorderLight)
                    ReportLine(s.totalCosts, Formatters.money(report.totalCosts, currency), bold = true, valueColor = KhedemtiColors.Amber)
                    ReportLine(s.projectedBenefit, Formatters.money(report.projectedBenefit, currency), bold = true, valueColor = KhedemtiColors.Emerald)
                }
            }
        }

        // Payment States Breakdown
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.paymentStates, style = MaterialTheme.typography.titleMedium)
                    val totalInv = max(1, filteredInvoices.size)
                    StateProgressRow(s.statusPaid, report.paidCount, totalInv, KhedemtiColors.Emerald)
                    StateProgressRow(s.statusPartial, report.partialCount, totalInv, KhedemtiColors.Amber)
                    StateProgressRow(s.statusUnpaid, report.unpaidCount, totalInv, KhedemtiColors.TextSecondary)
                    StateProgressRow(s.statusOverdue, report.overdueCount, totalInv, KhedemtiColors.Crimson)
                    HorizontalDivider(color = KhedemtiColors.BorderLight)
                    ReportLine(s.totalPending, Formatters.money(report.totalPending, currency), bold = true, valueColor = KhedemtiColors.Crimson)
                }
            }
        }

        // Work Overview Breakdown
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.workOverview, style = MaterialTheme.typography.titleMedium)
                    val totalTasks = max(1, filteredTasks.size)
                    StateProgressRow(s.taskCompleted, report.tasksCompleted, totalTasks, KhedemtiColors.Emerald)
                    StateProgressRow(s.taskInProgress, report.tasksInProgress, totalTasks, KhedemtiColors.Amber)
                    StateProgressRow(s.taskPlanned, report.tasksPlanned, totalTasks, KhedemtiColors.Navy)
                    StateProgressRow(s.taskPostponed, report.tasksPostponed, totalTasks, KhedemtiColors.Crimson)
                }
            }
        }

        // Material Amortization Breakdown
        item {
            val amortSummary = remember(state.purchases) {
                CostCalculator.buildAmortizationSummary(state.purchases)
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.amortizationTitle, style = MaterialTheme.typography.titleMedium)
                    ReportLine(s.monthlyAmortization, Formatters.money(amortSummary.totalMonthlyAmortization, currency), valueColor = KhedemtiColors.Indigo)
                    ReportLine(s.accumulatedAmortization, Formatters.money(amortSummary.totalAccumulatedAmortization, currency), valueColor = KhedemtiColors.Amber)
                    ReportLine(s.netBookValue, Formatters.money(amortSummary.totalNetBookValue, currency), bold = true, valueColor = KhedemtiColors.Navy)
                    if (amortSummary.items.isNotEmpty()) {
                        HorizontalDivider(color = KhedemtiColors.BorderLight)
                        amortSummary.items.forEach { item ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(item.itemName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Text(
                                        "${Formatters.money(item.monthlyAmortization, currency)}/m",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KhedemtiColors.Indigo
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { item.progressFraction },
                                    color = KhedemtiColors.Indigo,
                                    trackColor = KhedemtiColors.BorderLight,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Job Profitability & Invoice Cost Analysis List
        if (filteredInvoices.isNotEmpty()) {
            item {
                Text(s.invoiceCostAnalysis, style = MaterialTheme.typography.titleMedium)
            }
            items(filteredInvoices, key = { it.invoice.id }) { details ->
                val inv = details.invoice
                val breakdown = CostCalculator.calculateInvoiceCostBreakdown(
                    invoiceWithDetails = details,
                    purchases = state.purchases,
                    totalInvoiceCount = state.invoices.size.coerceAtLeast(1)
                )
                val st = CostCalculator.computeInvoiceStatus(inv.grandTotal, inv.paidAmount, inv.dueDate)
                val (bg, fg) = invoiceStatusColors(st)

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${inv.invoiceNumber} • ${inv.title}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            StatusPill(invoiceStatusLabel(st, s), bg, fg)
                        }
                        Text(inv.customerNameSnapshot, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${s.total}: ${Formatters.money(breakdown.invoiceGrandTotal, currency)}", style = MaterialTheme.typography.labelSmall)
                            Text("${s.cost}: ${Formatters.money(breakdown.totalCost, currency)}", style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.Amber)
                            Text(
                                "${s.profit}: ${Formatters.money(breakdown.netBenefit, currency)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (breakdown.netBenefit >= 0) KhedemtiColors.Emerald else KhedemtiColors.Crimson
                            )
                        }
                        if (breakdown.allocatedAmortization > 0.0) {
                            Text(
                                "${s.allocatedAmortization}: ${Formatters.money(breakdown.allocatedAmortization, currency)} • ${s.margin}: ${Formatters.percent(breakdown.marginPercent)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = KhedemtiColors.Indigo
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportLine(label: String, value: String, bold: Boolean = false, valueColor: Color = KhedemtiColors.TextPrimary) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
private fun StateProgressRow(label: String, count: Int, total: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
            Text("$count", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color)
        }
        LinearProgressIndicator(
            progress = { (count.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
            color = color,
            trackColor = KhedemtiColors.BorderLight,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}
