package com.khedemti.app.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.khedemti.app.data.entity.CompanyProfileEntity
import com.khedemti.app.ui.i18n.AppLanguage
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanySettingsScreen(
    company: CompanyProfileEntity,
    currentLanguage: AppLanguage,
    dbTableCounts: List<Pair<String, Int>> = emptyList(),
    onSelectLanguage: (AppLanguage) -> Unit,
    onSaveCompany: (CompanyProfileEntity) -> Unit,
    onOpenBackup: () -> Unit,
    onOpenSecurity: () -> Unit,
    onLoadDemoData: () -> Unit,
    onClearAllData: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var companyName by remember(company) { mutableStateOf(company.companyName) }
    var ownerName by remember(company) { mutableStateOf(company.ownerName) }
    var tradeType by remember(company) { mutableStateOf(company.tradeType) }
    var phone by remember(company) { mutableStateOf(company.phone) }
    var email by remember(company) { mutableStateOf(company.email) }
    var address by remember(company) { mutableStateOf(company.address) }
    var city by remember(company) { mutableStateOf(company.city) }
    var taxId by remember(company) { mutableStateOf(company.taxId) }
    var currencySymbol by remember(company) { mutableStateOf(company.currencySymbol) }
    var defaultTaxRate by remember(company) { mutableStateOf(company.defaultTaxRate.toString()) }
    var defaultLaborRate by remember(company) { mutableStateOf(company.defaultHourlyLaborRate.toString()) }
    var devisNotes by remember(company) { mutableStateOf(company.devisNotes) }
    var invoiceNotes by remember(company) { mutableStateOf(company.invoiceNotes) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(s.companySettings, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = KhedemtiColors.Navy)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Backup, Google Drive & Login Security card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KhedemtiColors.NavyContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(s.backupAndSecurity, style = MaterialTheme.typography.titleMedium, color = KhedemtiColors.Navy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = onOpenBackup,
                                colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Navy),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(s.tabBackup)
                            }
                            Button(
                                onClick = onOpenSecurity,
                                colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Amber),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(s.tabSecurity)
                            }
                        }
                    }
                }
            }

            // Language selector card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(s.language, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = currentLanguage == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    label = { Text(lang.label) }
                                )
                            }
                        }
                    }
                }
            }

            // Company details form
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(s.companyName, style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            label = { Text(s.companyName) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            label = { Text(s.ownerName) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tradeType,
                            onValueChange = { tradeType = it },
                            label = { Text(s.tradeType) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text(s.phone) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text(s.city) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text(s.email) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text(s.address) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = taxId,
                            onValueChange = { taxId = it },
                            label = { Text(s.taxId) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = currencySymbol,
                                onValueChange = { currencySymbol = it },
                                label = { Text(s.currencySymbol) },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = defaultTaxRate,
                                onValueChange = { defaultTaxRate = it },
                                label = { Text(s.defaultTaxRate) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = defaultLaborRate,
                            onValueChange = { defaultLaborRate = it },
                            label = { Text(s.defaultLaborRate) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = devisNotes,
                            onValueChange = { devisNotes = it },
                            label = { Text(s.devisDefaultNotes) },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = invoiceNotes,
                            onValueChange = { invoiceNotes = it },
                            label = { Text(s.invoiceDefaultNotes) },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                onSaveCompany(
                                    company.copy(
                                        companyName = companyName.trim().ifBlank { "Khedemti" },
                                        ownerName = ownerName.trim(),
                                        tradeType = tradeType.trim(),
                                        phone = phone.trim(),
                                        email = email.trim(),
                                        address = address.trim(),
                                        city = city.trim(),
                                        taxId = taxId.trim(),
                                        currencySymbol = currencySymbol.trim().ifBlank { "DA" },
                                        defaultTaxRate = defaultTaxRate.toDoubleOrNull() ?: 0.0,
                                        defaultHourlyLaborRate = defaultLaborRate.toDoubleOrNull() ?: 1500.0,
                                        languageCode = currentLanguage.code,
                                        devisNotes = devisNotes.trim(),
                                        invoiceNotes = invoiceNotes.trim()
                                    )
                                )
                                scope.launch { snackbarHostState.showSnackbar(s.savedSuccessfully) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(s.save)
                        }
                    }
                }
            }

            // Data management & SQLite overview
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(s.dataManagement, style = MaterialTheme.typography.titleMedium)
                        if (dbTableCounts.isNotEmpty()) {
                            Text(
                                "${s.sqliteDatabaseTitle} • ${s.sqliteSchemaVersion}",
                                style = MaterialTheme.typography.labelMedium,
                                color = KhedemtiColors.Navy,
                                fontWeight = FontWeight.Bold
                            )
                            dbTableCounts.forEach { (tableLabel, count) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(tableLabel, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
                                    Text("$count", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = KhedemtiColors.Navy)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    onLoadDemoData()
                                    scope.launch { snackbarHostState.showSnackbar(s.savedSuccessfully) }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(s.loadDemoData)
                            }
                            Button(
                                onClick = {
                                    onClearAllData()
                                    scope.launch { snackbarHostState.showSnackbar(s.savedSuccessfully) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Crimson),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(s.clearAllData)
                            }
                        }
                    }
                }
            }
        }
    }
}
