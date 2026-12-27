package com.khedemti.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.khedemti.app.KhedemtiApp
import com.khedemti.app.backup.BackupFileInfo
import com.khedemti.app.backup.BackupManager
import com.khedemti.app.backup.BackupSchedule
import com.khedemti.app.security.AuthConfig
import com.khedemti.app.security.AuthManager
import com.khedemti.app.ui.components.EmptyStateBox
import com.khedemti.app.ui.components.SimpleDropdownSelector
import com.khedemti.app.ui.components.StatusPill
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors
import com.khedemti.app.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupSecurityScreen(
    initialTab: Int = 0,
    authConfig: AuthConfig,
    onAuthConfigChanged: (AuthConfig) -> Unit,
    onLockNow: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val db = remember(context) { (context.applicationContext as KhedemtiApp).database }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var backupSettings by remember { mutableStateOf(BackupManager.loadSettings(context)) }
    var localBackups by remember { mutableStateOf(BackupManager.listLocalBackups(context)) }
    var pendingRestoreFile by remember { mutableStateOf<BackupFileInfo?>(null) }

    // Recovery key modal shown after enabling or regenerating key
    var displayedRecoveryKey by remember { mutableStateOf<String?>(null) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showDisableLoginDialog by remember { mutableStateOf(false) }
    var showRegenerateKeyDialog by remember { mutableStateOf(false) }

    // SAF launcher: Save directly to Google Drive or device file
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    BackupManager.writeBackupToDocumentUri(context, db, uri)
                }
                backupSettings = BackupManager.loadSettings(context)
                snackbarHostState.showSnackbar(if (res.isSuccess) s.backupSuccess else s.backupFailed)
            }
        }
    }

    // SAF launcher: Restore directly from Google Drive or device file
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    BackupManager.restoreBackupFromUri(context, db, uri)
                }
                snackbarHostState.showSnackbar(if (res.isSuccess) s.restoreSuccess else s.restoreFailed)
            }
        }
    }

    // SAF launcher: Pick persistent Drive/External folder for scheduled auto-sync
    val openTreeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            backupSettings = BackupManager.setExternalFolder(context, uri)
            scope.launch { snackbarHostState.showSnackbar(s.savedSuccessfully) }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(s.backupAndSecurity, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = KhedemtiColors.Navy)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = KhedemtiColors.Navy
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(s.tabBackup, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(s.tabSecurity, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium) }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Instant Backup & Google Drive Export/Import Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(s.lastBackup, style = MaterialTheme.typography.titleSmall)
                                    val lastText = if (backupSettings.lastBackupMillis > 0L) {
                                        "${Formatters.dateMillis(backupSettings.lastBackupMillis)} (${backupSettings.lastBackupTarget})"
                                    } else {
                                        s.neverBackedUp
                                    }
                                    Text(lastText, style = MaterialTheme.typography.labelSmall, color = KhedemtiColors.TextSecondary)
                                }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            val res = withContext(Dispatchers.IO) {
                                                BackupManager.createLocalBackup(context, db)
                                            }
                                            backupSettings = BackupManager.loadSettings(context)
                                            localBackups = BackupManager.listLocalBackups(context)
                                            snackbarHostState.showSnackbar(if (res.isSuccess) s.backupSuccess else s.backupFailed)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Navy),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(s.localBackupNow)
                                }

                                Button(
                                    onClick = { createDocumentLauncher.launch(BackupManager.defaultBackupFileName()) },
                                    colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Emerald),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(s.saveToGoogleDrive)
                                }

                                OutlinedButton(
                                    onClick = { openDocumentLauncher.launch(arrayOf("application/json", "*/*")) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(s.restoreFromFileOrDrive)
                                }
                            }
                        }
                    }

                    // Backup Planification (Scheduler) + Auto-Sync Folder
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = KhedemtiColors.Amber)
                                    Text(s.backupSchedule, style = MaterialTheme.typography.titleMedium)
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val scheduleItems = listOf(
                                        BackupSchedule.OFF to s.scheduleOff,
                                        BackupSchedule.DAILY to s.scheduleDaily,
                                        BackupSchedule.WEEKLY to s.scheduleWeekly,
                                        BackupSchedule.MONTHLY to s.scheduleMonthly
                                    )
                                    scheduleItems.forEach { (sched, label) ->
                                        FilterChip(
                                            selected = backupSettings.schedule == sched,
                                            onClick = {
                                                backupSettings = BackupManager.updateSchedule(context, sched)
                                                scope.launch { snackbarHostState.showSnackbar(s.savedSuccessfully) }
                                            },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }

                                HorizontalDivider(color = KhedemtiColors.BorderLight)

                                Text(s.autoSyncFolder, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (backupSettings.externalFolderName.isNotBlank()) {
                                        backupSettings.externalFolderName
                                    } else {
                                        s.noSyncFolderSelected
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KhedemtiColors.TextSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { openTreeLauncher.launch(null) }) {
                                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(s.chooseSyncFolder)
                                    }
                                    if (backupSettings.externalFolderUri.isNotBlank()) {
                                        TextButton(onClick = {
                                            backupSettings = BackupManager.clearExternalFolder(context)
                                        }) {
                                            Text(s.clearSyncFolder, color = KhedemtiColors.Crimson)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Local backups history list
                    item {
                        Text(s.localBackupsHistory, style = MaterialTheme.typography.titleMedium)
                    }

                    if (localBackups.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                EmptyStateBox(Icons.Default.Backup, s.noBackupsYet)
                            }
                        }
                    } else {
                        items(localBackups, key = { it.filePath }) { file ->
                            val sizeKb = (file.sizeBytes / 1024.0).coerceAtLeast(0.1)
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(file.fileName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${Formatters.dateMillis(file.lastModified)} • ${Formatters.number(sizeKb)} KB",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KhedemtiColors.TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { pendingRestoreFile = file },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(s.restore, style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                BackupManager.shareBackupToGoogleDrive(context, file.filePath)
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(s.sendToDrive, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        IconButton(onClick = {
                                            BackupManager.deleteLocalBackup(file.filePath)
                                            localBackups = BackupManager.listLocalBackups(context)
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Login & Security Tab
                SecurityTabContent(
                    authConfig = authConfig,
                    onEnableLogin = { username, pass, q1, a1, q2, a2 ->
                        val key = AuthManager.enableLogin(context, username, pass, q1, a1, q2, a2)
                        onAuthConfigChanged(AuthManager.loadConfig(context))
                        displayedRecoveryKey = key
                    },
                    onOpenChangePassword = { showChangePasswordDialog = true },
                    onOpenRegenerateKey = { showRegenerateKeyDialog = true },
                    onOpenDisableLogin = { showDisableLoginDialog = true },
                    onLockNow = onLockNow
                )
            }
        }
    }

    // Confirm Restore Dialog
    pendingRestoreFile?.let { file ->
        AlertDialog(
            onDismissRequest = { pendingRestoreFile = null },
            title = { Text(s.restore) },
            text = { Text("${s.confirmRestore}\n\n${file.fileName}") },
            confirmButton = {
                TextButton(onClick = {
                    val target = file
                    pendingRestoreFile = null
                    scope.launch {
                        val res = withContext(Dispatchers.IO) {
                            BackupManager.restoreBackupFromFile(db, target.filePath)
                        }
                        snackbarHostState.showSnackbar(if (res.isSuccess) s.restoreSuccess else s.restoreFailed)
                    }
                }) { Text(s.restore, color = KhedemtiColors.Emerald, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { pendingRestoreFile = null }) { Text(s.cancel) } }
        )
    }

    // Recovery Key display dialog (shown once upon setup/regeneration)
    displayedRecoveryKey?.let { key ->
        AlertDialog(
            onDismissRequest = { displayedRecoveryKey = null },
            title = { Text(s.recoveryKeyTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(s.recoveryKeyNotice, style = MaterialTheme.typography.bodySmall)
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = KhedemtiColors.AmberContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78350F)
                            )
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(key))
                                scope.launch { snackbarHostState.showSnackbar(s.copied) }
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = s.copyKey, tint = KhedemtiColors.Amber)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { displayedRecoveryKey = null }) {
                    Text(s.close, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            onSubmit = { current, next ->
                val ok = AuthManager.changePassword(context, current, next)
                if (ok) {
                    showChangePasswordDialog = false
                    scope.launch { snackbarHostState.showSnackbar(s.passwordUpdated) }
                }
                ok
            },
            onDismiss = { showChangePasswordDialog = false }
        )
    }

    if (showDisableLoginDialog) {
        VerifyCurrentPasswordDialog(
            title = s.disableLoginProtection,
            confirmLabel = s.disableLoginProtection,
            confirmColor = KhedemtiColors.Crimson,
            onVerify = { current ->
                val ok = AuthManager.disableLogin(context, current)
                if (ok) {
                    onAuthConfigChanged(AuthManager.loadConfig(context))
                    showDisableLoginDialog = false
                    scope.launch { snackbarHostState.showSnackbar(s.savedSuccessfully) }
                }
                ok
            },
            onDismiss = { showDisableLoginDialog = false }
        )
    }

    if (showRegenerateKeyDialog) {
        VerifyCurrentPasswordDialog(
            title = s.regenerateRecoveryKey,
            confirmLabel = s.regenerateRecoveryKey,
            confirmColor = KhedemtiColors.Navy,
            onVerify = { current ->
                val newKey = AuthManager.regenerateRecoveryKey(context, current)
                if (newKey != null) {
                    onAuthConfigChanged(AuthManager.loadConfig(context))
                    showRegenerateKeyDialog = false
                    displayedRecoveryKey = newKey
                    true
                } else {
                    false
                }
            },
            onDismiss = { showRegenerateKeyDialog = false }
        )
    }
}

@Composable
private fun SecurityTabContent(
    authConfig: AuthConfig,
    onEnableLogin: (String, String, Int, String, Int, String) -> Unit,
    onOpenChangePassword: () -> Unit,
    onOpenRegenerateKey: () -> Unit,
    onOpenDisableLogin: () -> Unit,
    onLockNow: () -> Unit
) {
    val s = LocalAppStrings.current

    var username by remember(authConfig.username) { mutableStateOf(authConfig.username.ifBlank { "admin" }) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var q1Idx by remember { mutableIntStateOf(0) }
    var a1 by remember { mutableStateOf("") }
    var q2Idx by remember { mutableIntStateOf(1) }
    var a2 by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = null,
                        tint = if (authConfig.enabled) KhedemtiColors.Emerald else KhedemtiColors.TextSecondary
                    )
                    Column {
                        Text(s.loginRequiredStatus, style = MaterialTheme.typography.titleMedium)
                        if (authConfig.enabled && authConfig.username.isNotBlank()) {
                            Text("${s.username}: ${authConfig.username}", style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
                        }
                    }
                }
                StatusPill(
                    text = if (authConfig.enabled) s.loginEnabled else s.loginDisabled,
                    containerColor = if (authConfig.enabled) KhedemtiColors.EmeraldContainer else Color(0xFFE2E8F0),
                    contentColor = if (authConfig.enabled) KhedemtiColors.Emerald else KhedemtiColors.TextSecondary
                )
            }
        }

        if (!authConfig.enabled) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(s.enableLoginProtection, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text(s.username) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMsg = null
                        },
                        label = { Text(s.password) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMsg = null
                        },
                        label = { Text(s.confirmPassword) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = KhedemtiColors.BorderLight)

                    val questionIndices = s.securityQuestions.indices.toList()
                    SimpleDropdownSelector(
                        label = s.securityQuestion1,
                        options = questionIndices,
                        selectedOption = q1Idx,
                        optionLabel = { s.securityQuestions[it] },
                        onSelect = { q1Idx = it }
                    )
                    OutlinedTextField(
                        value = a1,
                        onValueChange = {
                            a1 = it
                            errorMsg = null
                        },
                        label = { Text(s.securityAnswer) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    SimpleDropdownSelector(
                        label = s.securityQuestion2,
                        options = questionIndices,
                        selectedOption = q2Idx,
                        optionLabel = { s.securityQuestions[it] },
                        onSelect = { q2Idx = it }
                    )
                    OutlinedTextField(
                        value = a2,
                        onValueChange = {
                            a2 = it
                            errorMsg = null
                        },
                        label = { Text(s.securityAnswer) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMsg?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.Crimson)
                    }

                    Button(
                        onClick = {
                            when {
                                password.length < 4 -> errorMsg = s.passwordTooShort
                                password != confirmPassword -> errorMsg = s.passwordsDoNotMatch
                                a1.isBlank() || a2.isBlank() -> errorMsg = s.securityAnswer
                                else -> onEnableLogin(username, password, q1Idx, a1, q2Idx, a2)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Navy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.enableLoginProtection)
                    }
                }
            }
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onLockNow,
                        colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Amber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.lockApp)
                    }
                    OutlinedButton(onClick = onOpenChangePassword, modifier = Modifier.fillMaxWidth()) {
                        Text(s.changePassword)
                    }
                    OutlinedButton(onClick = onOpenRegenerateKey, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.regenerateRecoveryKey)
                    }
                    Button(
                        onClick = onOpenDisableLogin,
                        colors = ButtonDefaults.buttonColors(containerColor = KhedemtiColors.Crimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.disableLoginProtection)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangePasswordDialog(
    onSubmit: (String, String) -> Boolean,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.changePassword) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it; errorMsg = null },
                    label = { Text(s.currentPassword) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = next,
                    onValueChange = { next = it; errorMsg = null },
                    label = { Text(s.newPassword) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it; errorMsg = null },
                    label = { Text(s.confirmPassword) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.Crimson) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    next.length < 4 -> errorMsg = s.passwordTooShort
                    next != confirm -> errorMsg = s.passwordsDoNotMatch
                    !onSubmit(current, next) -> errorMsg = s.invalidCredentials
                }
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun VerifyCurrentPasswordDialog(
    title: String,
    confirmLabel: String,
    confirmColor: Color,
    onVerify: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var current by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it; errorMsg = null },
                    label = { Text(s.currentPassword) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.Crimson) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (!onVerify(current)) errorMsg = s.invalidCredentials
            }) { Text(confirmLabel, color = confirmColor, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}
