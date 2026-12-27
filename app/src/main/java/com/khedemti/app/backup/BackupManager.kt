package com.khedemti.app.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import androidx.room.withTransaction
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.khedemti.app.data.database.KhedemtiDatabase
import com.khedemti.app.data.entity.CompanyProfileEntity
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

enum class BackupSchedule(val code: String, val intervalDays: Long) {
    OFF("OFF", 0L),
    DAILY("DAILY", 1L),
    WEEKLY("WEEKLY", 7L),
    MONTHLY("MONTHLY", 30L);

    companion object {
        fun fromCode(code: String?): BackupSchedule =
            entries.firstOrNull { it.code == code } ?: OFF
    }
}

data class BackupFileInfo(
    val fileName: String,
    val filePath: String,
    val sizeBytes: Long,
    val lastModified: Long
)

data class BackupSettings(
    val schedule: BackupSchedule = BackupSchedule.OFF,
    val lastBackupMillis: Long = 0L,
    val lastBackupTarget: String = "",
    val externalFolderUri: String = "",
    val externalFolderName: String = "",
    val includeExternalFolderOnSchedule: Boolean = true
)

data class RestoreSummary(
    val vendors: Int,
    val customers: Int,
    val products: Int,
    val devis: Int,
    val invoices: Int,
    val tasks: Int
)

object BackupManager {

    private const val PREFS_NAME = "khedemti_backup_prefs"
    private const val KEY_SCHEDULE = "backup_schedule"
    private const val KEY_LAST_BACKUP = "last_backup_millis"
    private const val KEY_LAST_TARGET = "last_backup_target"
    private const val KEY_FOLDER_URI = "external_folder_uri"
    private const val KEY_FOLDER_NAME = "external_folder_name"
    private const val KEY_INCLUDE_FOLDER = "include_folder_on_schedule"
    private const val WORK_NAME = "khedemti_scheduled_backup"
    private const val MAX_LOCAL_BACKUPS = 20

    private val fileTimestampFormat = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")

    fun backupDirectory(context: Context): File =
        File(context.filesDir, "backups").apply { mkdirs() }

    fun defaultBackupFileName(): String =
        "khedemti_backup_${LocalDateTime.now().format(fileTimestampFormat)}.json"

    fun loadSettings(context: Context): BackupSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return BackupSettings(
            schedule = BackupSchedule.fromCode(prefs.getString(KEY_SCHEDULE, BackupSchedule.OFF.code)),
            lastBackupMillis = prefs.getLong(KEY_LAST_BACKUP, 0L),
            lastBackupTarget = prefs.getString(KEY_LAST_TARGET, "") ?: "",
            externalFolderUri = prefs.getString(KEY_FOLDER_URI, "") ?: "",
            externalFolderName = prefs.getString(KEY_FOLDER_NAME, "") ?: "",
            includeExternalFolderOnSchedule = prefs.getBoolean(KEY_INCLUDE_FOLDER, true)
        )
    }

    fun setExternalFolder(context: Context, uri: Uri): BackupSettings {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
        val doc = DocumentFile.fromTreeUri(context, uri)
        val displayName = doc?.name ?: uri.lastPathSegment ?: "Google Drive / Folder"
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FOLDER_URI, uri.toString())
            .putString(KEY_FOLDER_NAME, displayName)
            .apply()
        return loadSettings(context)
    }

    fun clearExternalFolder(context: Context): BackupSettings {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_FOLDER_URI)
            .remove(KEY_FOLDER_NAME)
            .apply()
        return loadSettings(context)
    }

    fun updateSchedule(context: Context, schedule: BackupSchedule): BackupSettings {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SCHEDULE, schedule.code)
            .apply()

        runCatching {
            val wm = WorkManager.getInstance(context.applicationContext)
            if (schedule == BackupSchedule.OFF) {
                wm.cancelUniqueWork(WORK_NAME)
            } else {
                val req = PeriodicWorkRequestBuilder<ScheduledBackupWorker>(
                    schedule.intervalDays,
                    TimeUnit.DAYS
                ).build()
                wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, req)
            }
        }
        return loadSettings(context)
    }

    private fun recordBackupSuccess(context: Context, target: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_BACKUP, System.currentTimeMillis())
            .putString(KEY_LAST_TARGET, target)
            .apply()
    }

    suspend fun exportDatabaseToJson(db: KhedemtiDatabase): String {
        val payload = KhedemtiBackupPayload(
            company = db.companyProfileDao().getProfile() ?: CompanyProfileEntity(),
            categories = db.categoryDao().getAll(),
            vendors = db.vendorDao().getAll(),
            customers = db.customerDao().getAll(),
            products = db.productDao().getAll(),
            purchases = db.productPurchaseDao().getAll(),
            devis = db.devisDao().getAllDevis(),
            devisItems = db.devisDao().getAllDevisItems(),
            invoices = db.invoiceDao().getAllInvoices(),
            invoiceItems = db.invoiceDao().getAllInvoiceItems(),
            payments = db.paymentDao().getAll(),
            purchaseOrders = db.purchaseOrderDao().getAllOrders(),
            purchaseOrderItems = db.purchaseOrderDao().getAllOrderItems(),
            deliveryNotes = db.deliveryNoteDao().getAllDeliveryNotes(),
            deliveryNoteItems = db.deliveryNoteDao().getAllDeliveryNoteItems(),
            tasks = db.workTaskDao().getAll()
        )
        return BackupSerializer.toJson(payload)
    }

    suspend fun restoreDatabaseFromJson(db: KhedemtiDatabase, json: String): RestoreSummary {
        val payload = BackupSerializer.fromJson(json)
        db.withTransaction {
            db.paymentDao().deleteAll()
            db.deliveryNoteDao().deleteAll()
            db.purchaseOrderDao().deleteAll()
            db.workTaskDao().deleteAll()
            db.productPurchaseDao().deleteAll()
            db.invoiceDao().deleteAll()
            db.devisDao().deleteAll()
            db.productDao().deleteAll()
            db.categoryDao().deleteAll()
            db.customerDao().deleteAll()
            db.vendorDao().deleteAll()

            db.companyProfileDao().upsert(payload.company.copy(id = 1))
            if (payload.categories.isNotEmpty()) db.categoryDao().insertAll(payload.categories)
            if (payload.vendors.isNotEmpty()) db.vendorDao().insertAll(payload.vendors)
            if (payload.customers.isNotEmpty()) db.customerDao().insertAll(payload.customers)
            if (payload.products.isNotEmpty()) db.productDao().insertAll(payload.products)
            if (payload.devis.isNotEmpty()) db.devisDao().insertAllDevis(payload.devis)
            if (payload.devisItems.isNotEmpty()) db.devisDao().insertItems(payload.devisItems)
            if (payload.invoices.isNotEmpty()) db.invoiceDao().insertAllInvoices(payload.invoices)
            if (payload.invoiceItems.isNotEmpty()) db.invoiceDao().insertItems(payload.invoiceItems)
            if (payload.purchases.isNotEmpty()) db.productPurchaseDao().insertAll(payload.purchases)
            if (payload.payments.isNotEmpty()) db.paymentDao().insertAll(payload.payments)
            if (payload.purchaseOrders.isNotEmpty()) db.purchaseOrderDao().insertAllOrders(payload.purchaseOrders)
            if (payload.purchaseOrderItems.isNotEmpty()) db.purchaseOrderDao().insertItems(payload.purchaseOrderItems)
            if (payload.deliveryNotes.isNotEmpty()) db.deliveryNoteDao().insertAllDeliveryNotes(payload.deliveryNotes)
            if (payload.deliveryNoteItems.isNotEmpty()) db.deliveryNoteDao().insertItems(payload.deliveryNoteItems)
            if (payload.tasks.isNotEmpty()) db.workTaskDao().insertAll(payload.tasks)
        }
        return RestoreSummary(
            vendors = payload.vendors.size,
            customers = payload.customers.size,
            products = payload.products.size,
            devis = payload.devis.size,
            invoices = payload.invoices.size,
            tasks = payload.tasks.size
        )
    }

    suspend fun createLocalBackup(
        context: Context,
        db: KhedemtiDatabase,
        prefix: String = "khedemti_backup"
    ): Result<BackupFileInfo> = runCatching {
        val json = exportDatabaseToJson(db)
        val fileName = "${prefix}_${LocalDateTime.now().format(fileTimestampFormat)}.json"
        val outFile = File(backupDirectory(context), fileName)
        outFile.writeText(json, Charsets.UTF_8)

        pruneOldBackups(context)

        // Also mirror to persisted external/Drive folder if configured
        val settings = loadSettings(context)
        var targetLabel = "Local"
        if (settings.includeExternalFolderOnSchedule && settings.externalFolderUri.isNotBlank()) {
            val folderWritten = writeJsonToTreeFolder(context, Uri.parse(settings.externalFolderUri), fileName, json)
            if (folderWritten) {
                targetLabel = "Local + ${settings.externalFolderName}"
            }
        }
        recordBackupSuccess(context, targetLabel)

        BackupFileInfo(
            fileName = outFile.name,
            filePath = outFile.absolutePath,
            sizeBytes = outFile.length(),
            lastModified = outFile.lastModified()
        )
    }

    suspend fun writeBackupToDocumentUri(
        context: Context,
        db: KhedemtiDatabase,
        uri: Uri
    ): Result<Unit> = runCatching {
        val json = exportDatabaseToJson(db)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(json.toByteArray(Charsets.UTF_8))
        } ?: error("Cannot open output stream")
        recordBackupSuccess(context, "Google Drive / File")
    }

    suspend fun restoreBackupFromFile(db: KhedemtiDatabase, filePath: String): Result<RestoreSummary> =
        runCatching {
            val json = File(filePath).readText(Charsets.UTF_8)
            restoreDatabaseFromJson(db, json)
        }

    suspend fun restoreBackupFromUri(
        context: Context,
        db: KhedemtiDatabase,
        uri: Uri
    ): Result<RestoreSummary> = runCatching {
        val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
            it.readText()
        } ?: error("Cannot read backup file")
        restoreDatabaseFromJson(db, json)
    }

    fun listLocalBackups(context: Context): List<BackupFileInfo> {
        val dir = backupDirectory(context)
        return dir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            ?.map {
                BackupFileInfo(
                    fileName = it.name,
                    filePath = it.absolutePath,
                    sizeBytes = it.length(),
                    lastModified = it.lastModified()
                )
            }
            .orEmpty()
    }

    fun deleteLocalBackup(filePath: String): Boolean = runCatching {
        File(filePath).delete()
    }.getOrDefault(false)

    fun shareBackupToGoogleDrive(context: Context, filePath: String): Boolean = runCatching {
        val file = File(filePath)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val driveIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            setPackage("com.google.android.apps.docs")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val canHandleDrive = driveIntent.resolveActivity(context.packageManager) != null
        if (canHandleDrive) {
            context.startActivity(driveIntent)
        } else {
            val generic = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(generic, file.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
        true
    }.getOrDefault(false)

    private fun writeJsonToTreeFolder(context: Context, treeUri: Uri, fileName: String, json: String): Boolean =
        runCatching {
            val tree = DocumentFile.fromTreeUri(context, treeUri) ?: return false
            val doc = tree.createFile("application/json", fileName) ?: return false
            context.contentResolver.openOutputStream(doc.uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: return false
            true
        }.getOrDefault(false)

    private fun pruneOldBackups(context: Context) {
        val files = backupDirectory(context)
            .listFiles()
            ?.filter { it.isFile && it.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            ?: return
        files.drop(MAX_LOCAL_BACKUPS).forEach { it.delete() }
    }
}
