package com.khedemti.app.backup

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.khedemti.app.data.database.KhedemtiDatabase

class ScheduledBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = KhedemtiDatabase.getInstance(applicationContext)
        val outcome = BackupManager.createLocalBackup(
            context = applicationContext,
            db = db,
            prefix = "khedemti_auto"
        )
        return if (outcome.isSuccess) Result.success() else Result.retry()
    }
}
