package com.khedemti.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.khedemti.app.data.entity.DevisStatus
import com.khedemti.app.domain.CostCalculator
import com.khedemti.app.ui.components.EmptyStateBox
import com.khedemti.app.ui.components.KpiCard
import com.khedemti.app.ui.components.StatusPill
import com.khedemti.app.ui.components.taskStatusColors
import com.khedemti.app.ui.components.taskStatusLabel
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors
import com.khedemti.app.ui.viewmodel.KhedemtiUiState
import com.khedemti.app.util.Formatters
import java.time.LocalDate

@Composable
fun DashboardScreen(
    state: KhedemtiUiState,
    onNavigateToCalendar: () -> Unit,
    onNavigateToDevis: () -> Unit,
    onNavigateToInvoices: () -> Unit,
    onNavigateToPurchases: () -> Unit,
    onNavigateToReports: () -> Unit
) {
    val s = LocalAppStrings.current
    val currency = state.company.currencySymbol
    val todayEpoch = remember { LocalDate.now().toEpochDay() }

    val report = remember(state.invoices, state.payments, state.purchases, state.tasks) {
        CostCalculator.buildFinancialReport(
            invoices = state.invoices.map { it.invoice },
            payments = state.payments,
            purchases = state.purchases,
            tasks = state.tasks
        )
    }

    val todayTasks = remember(state.tasks, todayEpoch) {
        state.tasks.filter { it.scheduledEpochDay == todayEpoch }
    }
    val openDevisCount = remember(state.devisList) {
        state.devisList.count { it.devis.status == DevisStatus.DRAFT || it.devis.status == DevisStatus.SENT }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(KhedemtiColors.Navy, KhedemtiColors.NavyLight)
                        )
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = state.company.companyName.ifBlank { s.appName },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = state.company.tradeType.ifBlank { s.tagline },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = s.netBenefit,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Text(
                                text = Formatters.money(report.realizedBenefit, currency),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color(0xFFFDE68A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = s.openDevis,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Text(
                                text = "$openDevisCount",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // KPI Grid 2x2
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        label = s.monthlyRevenue,
                        value = Formatters.money(report.totalCollected, currency),
                        accentColor = KhedemtiColors.Emerald,
                        icon = Icons.Default.Payments,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToReports() }
                    )
                    KpiCard(
                        label = s.totalCosts,
                        value = Formatters.money(report.totalCosts, currency),
                        accentColor = KhedemtiColors.Amber,
                        icon = Icons.Default.AccountBalanceWallet,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToPurchases() }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        label = s.pendingPayments,
                        value = Formatters.money(report.totalPending, currency),
                        accentColor = KhedemtiColors.Crimson,
                        icon = Icons.Default.HourglassBottom,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToInvoices() }
                    )
                    KpiCard(
                        label = s.projectedBenefit,
                        value = Formatters.money(report.projectedBenefit, currency),
                        subtitle = "${s.margin}: ${Formatters.percent(report.profitMarginPercent)}",
                        accentColor = KhedemtiColors.Navy,
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToReports() }
                    )
                }
            }
        }

        // Quick Actions
        item {
            Text(
                text = s.quickActions,
                style = MaterialTheme.typography.titleMedium,
                color = KhedemtiColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = s.newDevis,
                    icon = Icons.Default.Description,
                    color = KhedemtiColors.Navy,
                    onClick = onNavigateToDevis,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = s.newInvoice,
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    color = KhedemtiColors.Emerald,
                    onClick = onNavigateToInvoices,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = s.newTask,
                    icon = Icons.Default.AddTask,
                    color = KhedemtiColors.Amber,
                    onClick = onNavigateToCalendar,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = s.logPurchase,
                    icon = Icons.Default.ShoppingBag,
                    color = KhedemtiColors.Indigo,
                    onClick = onNavigateToPurchases,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Today's Schedule header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.todaySchedule,
                    style = MaterialTheme.typography.titleMedium,
                    color = KhedemtiColors.TextPrimary
                )
                TextButton(onClick = onNavigateToCalendar) {
                    Text(s.viewAll)
                }
            }
        }

        if (todayTasks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    EmptyStateBox(
                        icon = Icons.Default.CalendarMonth,
                        message = s.noTasksToday
                    )
                }
            }
        } else {
            items(todayTasks, key = { it.id }) { task ->
                val (bg, fg) = taskStatusColors(task.status)
                val tagColor = KhedemtiColors.TaskTagPalette[task.colorTag.coerceIn(0, KhedemtiColors.TaskTagPalette.lastIndex)]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToCalendar() },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(tagColor)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = listOf(
                                    Formatters.hourRange(task.startHour, task.durationHours),
                                    task.customerNameSnapshot,
                                    task.location
                                ).filter { it.isNotBlank() }.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = KhedemtiColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPill(
                            text = taskStatusLabel(task.status, s),
                            containerColor = bg,
                            contentColor = fg
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = KhedemtiColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
