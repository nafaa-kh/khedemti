package com.khedemti.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.khedemti.app.data.entity.DevisStatus
import com.khedemti.app.data.entity.InvoiceStatus
import com.khedemti.app.data.entity.PaymentMethod
import com.khedemti.app.data.entity.TaskPriority
import com.khedemti.app.data.entity.TaskStatus
import com.khedemti.app.ui.i18n.AppStrings
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors

@Composable
fun KpiCard(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = KhedemtiColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = KhedemtiColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(s.search) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun EmptyStateBox(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = KhedemtiColors.TextSecondary.copy(alpha = 0.45f),
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = KhedemtiColors.TextSecondary
        )
    }
}

@Composable
fun ConfirmDeleteDialog(
    itemName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.confirmDelete) },
        text = { Text(itemName) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(s.delete, color = KhedemtiColors.Crimson, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SimpleDropdownSelector(
    label: String,
    options: List<T>,
    selectedOption: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedOption?.let(optionLabel) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable, enabled = true)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun devisStatusLabel(status: String, s: AppStrings): String = when (status) {
    DevisStatus.DRAFT -> s.statusDraft
    DevisStatus.SENT -> s.statusSent
    DevisStatus.ACCEPTED -> s.statusAccepted
    DevisStatus.REJECTED -> s.statusRejected
    DevisStatus.CONVERTED -> s.statusConverted
    else -> status
}

fun devisStatusColors(status: String): Pair<Color, Color> = when (status) {
    DevisStatus.ACCEPTED -> KhedemtiColors.EmeraldContainer to KhedemtiColors.Emerald
    DevisStatus.CONVERTED -> KhedemtiColors.IndigoContainer to KhedemtiColors.Indigo
    DevisStatus.SENT -> KhedemtiColors.AmberContainer to KhedemtiColors.Amber
    DevisStatus.REJECTED -> KhedemtiColors.CrimsonContainer to KhedemtiColors.Crimson
    else -> Color(0xFFE2E8F0) to KhedemtiColors.TextSecondary
}

fun invoiceStatusLabel(status: String, s: AppStrings): String = when (status) {
    InvoiceStatus.PAID -> s.statusPaid
    InvoiceStatus.PARTIAL -> s.statusPartial
    InvoiceStatus.OVERDUE -> s.statusOverdue
    else -> s.statusUnpaid
}

fun invoiceStatusColors(status: String): Pair<Color, Color> = when (status) {
    InvoiceStatus.PAID -> KhedemtiColors.EmeraldContainer to KhedemtiColors.Emerald
    InvoiceStatus.PARTIAL -> KhedemtiColors.AmberContainer to KhedemtiColors.Amber
    InvoiceStatus.OVERDUE -> KhedemtiColors.CrimsonContainer to KhedemtiColors.Crimson
    else -> Color(0xFFE2E8F0) to KhedemtiColors.TextSecondary
}

fun paymentMethodLabel(method: String, s: AppStrings): String = when (method) {
    PaymentMethod.CASH -> s.methodCash
    PaymentMethod.CCP_BARIDIMOB -> s.methodCcp
    PaymentMethod.BANK_TRANSFER -> s.methodBank
    PaymentMethod.CHECK -> s.methodCheck
    PaymentMethod.CARD -> s.methodCard
    else -> s.methodOther
}

fun taskStatusLabel(status: String, s: AppStrings): String = when (status) {
    TaskStatus.PLANNED -> s.taskPlanned
    TaskStatus.IN_PROGRESS -> s.taskInProgress
    TaskStatus.COMPLETED -> s.taskCompleted
    TaskStatus.POSTPONED -> s.taskPostponed
    TaskStatus.CANCELLED -> s.taskCancelled
    else -> status
}

fun taskStatusColors(status: String): Pair<Color, Color> = when (status) {
    TaskStatus.COMPLETED -> KhedemtiColors.EmeraldContainer to KhedemtiColors.Emerald
    TaskStatus.IN_PROGRESS -> KhedemtiColors.AmberContainer to KhedemtiColors.Amber
    TaskStatus.POSTPONED -> KhedemtiColors.CrimsonContainer to KhedemtiColors.Crimson
    TaskStatus.CANCELLED -> Color(0xFFE2E8F0) to KhedemtiColors.TextSecondary
    else -> KhedemtiColors.NavyContainer to KhedemtiColors.Navy
}

fun priorityLabel(priority: String, s: AppStrings): String = when (priority) {
    TaskPriority.LOW -> s.priorityLow
    TaskPriority.HIGH -> s.priorityHigh
    TaskPriority.URGENT -> s.priorityUrgent
    else -> s.priorityMedium
}

fun productTypeLabel(type: String, s: AppStrings): String = when (type) {
    com.khedemti.app.data.entity.ProductType.AREA -> s.typeArea
    com.khedemti.app.data.entity.ProductType.LENGTH -> s.typeLength
    com.khedemti.app.data.entity.ProductType.VOLUME -> s.typeVolume
    com.khedemti.app.data.entity.ProductType.WEIGHT -> s.typeWeight
    com.khedemti.app.data.entity.ProductType.PACKAGE -> s.typePackage
    else -> s.typeUnit
}

fun productTypeShortLabel(type: String, s: AppStrings): String =
    productTypeLabel(type, s).substringBefore(" (").substringBefore(" —")

fun productTypeColors(type: String): Pair<Color, Color> = when (type) {
    com.khedemti.app.data.entity.ProductType.AREA -> KhedemtiColors.IndigoContainer to KhedemtiColors.Indigo
    com.khedemti.app.data.entity.ProductType.LENGTH -> KhedemtiColors.AmberContainer to KhedemtiColors.Amber
    com.khedemti.app.data.entity.ProductType.VOLUME -> KhedemtiColors.NavyContainer to KhedemtiColors.Navy
    com.khedemti.app.data.entity.ProductType.WEIGHT -> KhedemtiColors.EmeraldContainer to KhedemtiColors.Emerald
    com.khedemti.app.data.entity.ProductType.PACKAGE -> Color(0xFFF3E8FF) to Color(0xFF7C3AED)
    else -> Color(0xFFE2E8F0) to KhedemtiColors.TextSecondary
}
